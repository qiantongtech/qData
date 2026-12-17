#!/usr/bin/env python3
"""Run generated DAG cases through an existing distribution's real --check CLI.

The distribution is read-only: scripts/config are staged under the report directory,
and the original jars are symlinked. No job is submitted and no plugin is downloaded.
"""

import argparse
import concurrent.futures
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import signal
import subprocess
import time
import zipfile
from collections import Counter
from datetime import datetime, timezone


def digest(path):
    result = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            result.update(block)
    return result.hexdigest()


def prepare(home, root):
    stage = root / "seatunnel-home"
    stage.mkdir(parents=True, exist_ok=True)
    for name in ("bin", "config"):
        shutil.copytree(home / name, stage / name, dirs_exist_ok=True)
    for name in ("lib", "starter", "connectors", "plugins", "cli"):
        destination = stage / name
        if destination.is_symlink():
            if destination.resolve() != (home / name).resolve():
                raise ValueError("staged distribution points to a different home: " + str(destination))
        elif destination.exists():
            raise ValueError("expected a read-only jar-directory symlink: " + str(destination))
        else:
            destination.symlink_to(home / name, target_is_directory=True)
    artifacts = {}
    for name in ("starter/seatunnel-starter.jar", "lib/seatunnel-transforms-v2.jar", "connectors/plugin-mapping.properties"):
        path = home / name
        artifacts[name] = {"sha256": digest(path), "size": path.stat().st_size}
    with zipfile.ZipFile(home / "starter/seatunnel-starter.jar") as archive:
        manifest = archive.read("META-INF/MANIFEST.MF").decode("utf-8")
    match = re.search(r"^Implementation-Version:\s*(\S+)", manifest, re.MULTILINE)
    if not match or match.group(1) != "3.0.0":
        raise ValueError("the supplied starter is not SeaTunnel 3.0.0")
    inventory = [
        {"name": path.name, "size": path.stat().st_size, "mtimeNs": path.stat().st_mtime_ns}
        for path in sorted((home / "connectors").glob("*.jar"))
    ]
    environment = {"originalHome": str(home), "stagedHome": str(stage), "version": match.group(1),
                   "artifacts": artifacts, "connectors": inventory,
                   "java": subprocess.run(["java", "-version"], capture_output=True, text=True).stderr.strip()}
    environment["fingerprint"] = hashlib.sha256(json.dumps(environment, sort_keys=True).encode()).hexdigest()
    (root / "distribution.json").write_text(json.dumps(environment, ensure_ascii=False, indent=2) + "\n")
    # Existing rule extraction/equivalence tests can use the same local plugin bytes.
    plugin_dir = root / "plugin-jars"
    plugin_dir.mkdir(exist_ok=True)
    for source in sorted((home / "connectors").glob("*.jar")) + [home / "lib/seatunnel-transforms-v2.jar"]:
        name = "seatunnel-transforms-v2-3.0.0.jar" if source.name == "seatunnel-transforms-v2.jar" else source.name
        target = plugin_dir / name
        if not target.exists():
            target.symlink_to(source)
    return stage, environment


def reason(text):
    for line in text.splitlines():
        if "Reason:" in line:
            return line.split("Reason:", 1)[1].split("Declared options", 1)[0].strip()[:1200]
    lines = [line for line in text.splitlines() if "Exception" in line or "Error" in line]
    return (lines[0] if lines else text[-1200:]).strip()[:1200]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("seatunnel_home", type=Path)
    parser.add_argument("manifest", type=Path)
    parser.add_argument("--jobs", type=int, default=4)
    parser.add_argument("--timeout", type=int, default=60)
    parser.add_argument("--resume", action="store_true", help="reuse unchanged cases with previously expected results")
    args = parser.parse_args()
    if not 1 <= args.jobs <= 8 or args.timeout <= 0:
        parser.error("jobs must be 1..8 and timeout must be positive")
    home = args.seatunnel_home.resolve()
    manifest_path = args.manifest.resolve()
    root = manifest_path.parent
    manifest = json.loads(manifest_path.read_text())
    stage, environment = prepare(home, root)
    logs = root / "logs"
    logs.mkdir(exist_ok=True)
    old = {}
    report_path = root / "results.json"
    if args.resume and report_path.exists():
        previous = json.loads(report_path.read_text())
        if previous.get("environmentFingerprint") == environment["fingerprint"]:
            old = {entry["id"]: entry for entry in previous["results"]}

    def check(case):
        row = dict(case)
        row["reused"] = False
        if not re.fullmatch(r"[A-Za-z0-9_.-]+", row["id"]):
            raise ValueError("invalid case ID")
        if not row.get("conf"):
            row["status"] = "COMPILE_REJECTED_EXPECTED" if row["expected"] == "COMPILE_REJECTED" else "COMPILE_UNEXPECTED_REJECTION"
            return row
        path = (root / row["conf"]).resolve()
        path.relative_to(root / "conf")
        row["confSha256"] = digest(path)
        cached = old.get(row["id"])
        if cached and cached.get("confSha256") == row["confSha256"] and cached.get("expected") == row["expected"] \
                and cached.get("expectedReason") == row.get("expectedReason") and cached["status"] in {
            "PASS", "EXPECTED_REJECTION", "KNOWN_RULE_GAP", "PASS_RULE_GAP_NOT_PRESENT", "CHECKER_LIMITATION_CONFIRMED"
        }:
            for key in ("status", "exitCode", "elapsedSeconds", "log", "reason"):
                if key in cached:
                    row[key] = cached[key]
            row["reused"] = True
            return row
        log = logs / (row["id"] + ".log")
        started = time.monotonic()
        with log.open("w") as stream:
            process = subprocess.Popen(
                ["bash", str(stage / "bin/seatunnel.sh"), "--config", str(path), "--check"],
                cwd=root, stdout=stream, stderr=subprocess.STDOUT, start_new_session=True)
            try:
                code = process.wait(timeout=args.timeout)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, signal.SIGKILL)
                process.wait()
                code = -1
        output = log.read_text(errors="replace")
        row.update({"exitCode": code, "elapsedSeconds": round(time.monotonic() - started, 3),
                    "log": str(log.relative_to(root)), "reason": "" if code == 0 else reason(output)})
        if code == 0:
            row["status"] = "UNEXPECTED_PASS" if row["expected"] == "FAIL" else (
                "PASS_RULE_GAP_NOT_PRESENT" if row["expected"] == "KNOWN_RULE_GAP" else (
                    "CHECKER_LIMITATION_CONFIRMED" if row["expected"] == "STATIC_LIMITATION" else "PASS"))
        elif row["expected"] == "FAIL" and code != -1 and any(
            marker in output for marker in ("Static analysis failed", "ConfigException$Parse", "ConfigCheckException")
        ):
            row["status"] = "EXPECTED_REJECTION" if row.get("expectedReason", "").lower() in output.lower() else "UNEXPECTED_FAILURE_KIND"
        elif row["expected"] == "KNOWN_RULE_GAP" and "Connector 'Jdbc' has unknown option keys: [table]" in output:
            row["status"] = "KNOWN_RULE_GAP"
        else:
            row["status"] = "UNEXPECTED_FAILURE"
        return row

    started = time.monotonic()
    results = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.jobs) as pool:
        futures = [pool.submit(check, case) for case in manifest["cases"]]
        for future in concurrent.futures.as_completed(futures):
            results.append(future.result())
            if len(results) % 50 == 0:
                print("--check completed: {}/{} {}".format(len(results), len(futures), dict(Counter(r["status"] for r in results))), flush=True)
    results.sort(key=lambda row: row["id"])
    summary = dict(Counter(row["status"] for row in results))
    report = {"checkedAtUtc": datetime.now(timezone.utc).isoformat(), "validationScope": "STATIC_OFFICIAL_CLI",
              "environmentFingerprint": environment["fingerprint"], "coverage": manifest["coverage"],
              "elapsedSeconds": round(time.monotonic() - started, 3), "summary": summary, "results": results}
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n")
    print(json.dumps(summary, ensure_ascii=False), flush=True)
    print("Full report: " + str(report_path), flush=True)
    return 1 if any("UNEXPECTED" in row["status"] for row in results) else 0


if __name__ == "__main__":
    raise SystemExit(main())
