"""运行集成测试场景：写出请求 JSON、在 st-it-runner 容器内运行 SeaTunnel 3.0.0、核对目标端数据。

用法：python3 harness.py write            写出 req/*.json
      python3 harness.py run [名称,...]   运行（需先用 ItGen 生成 conf）
由 run_all.sh 调用，IT_WORK、ST_RUN_HOME 来自 env.sh。
"""
import json
import os
import re
import subprocess
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from scenarios import SCENARIOS  # noqa: E402

BASE = os.environ["IT_WORK"]
HOME = os.environ["ST_RUN_HOME"]
ORA = "export ORACLE_HOME=/u01/app/oracle/product/11.2.0/xe; $ORACLE_HOME/bin/sqlplus -s system/oracle@localhost:1521/XE"


def sh(args, stdin=None, timeout=120):
    p = subprocess.run(args, input=stdin, capture_output=True, text=True, timeout=timeout)
    return p.returncode, p.stdout, p.stderr


def query(db, q):
    if db == "mysql":
        out = sh(["docker", "exec", "st-it-mysql", "mysql", "-uroot", "-proot123", "-N", "-B", "-e", q])[1]
    elif db in ("doris", "starrocks"):
        host = "st-it-doris-fe" if db == "doris" else "st-it-starrocks"
        out = sh(["docker", "exec", "st-it-mysql", "mysql", "-h", host, "-P9030", "-uroot", "-N", "-B", "-e", q])[1]
    elif db == "pg":
        out = sh(["docker", "exec", "-i", "-e", "PGPASSWORD=pg123", "st-it-pg", "psql", "-U", "postgres", "-d", "shop", "-At"], q)[1]
    elif db == "oracle":
        out = sh(["docker", "exec", "-i", "st-it-oracle", "bash", "-c", ORA],
                 "set heading off feedback off pagesize 0 linesize 2000\n" + q + ";\nexit;\n")[1]
    elif db == "dm":
        raw = sh(["docker", "exec", "-i", "st-it-dm8", "bash", "-c", "cd /home/dmdba/dmdbms/bin && ./disql -S SYSDBA/SYSDBA@localhost:5236"],
                 q + ";\nexit;\n")[1]
        m = re.search(r"^\s*1\s+(\S.*?)\s*$", raw, re.M)
        out = m.group(1) if m else raw
    elif db == "mongo":
        out = sh(["docker", "exec", "st-it-mongo", "mongosh", "--quiet", "shop", "--eval", q])[1]
    elif db == "redis":
        out = sh(["docker", "exec", "st-it-redis", "redis-cli"] + q.split())[1]
    elif db == "kafka_count":
        out = sh(["docker", "exec", "st-it-kafka", "kafka-console-consumer.sh", "--bootstrap-server", "localhost:9092",
                  "--topic", q, "--from-beginning", "--timeout-ms", "8000"], timeout=60)[1]
        out = str(len([line for line in out.splitlines() if line.strip()]))
    elif db == "file_lines":
        n = 0
        for root, _, files in os.walk(q):
            for f in files:
                with open(os.path.join(root, f)) as fh:
                    n += len([line for line in fh if line.strip()])
        out = str(n)
    else:
        raise ValueError(db)
    return out.strip()


def execute(item):
    db = item[0]
    if db == "kafka_produce":
        return sh(["docker", "exec", "-i", "st-it-kafka", "kafka-console-producer.sh", "--bootstrap-server", "localhost:9092",
                   "--topic", item[1]], item[2] + "\n")
    stmt = item[1]
    if db == "mysql":
        return sh(["docker", "exec", "st-it-mysql", "mysql", "-uroot", "-proot123", "-e", stmt])
    if db == "pg":
        return sh(["docker", "exec", "-i", "-e", "PGPASSWORD=pg123", "st-it-pg", "psql", "-U", "postgres", "-d", "shop"], stmt)
    if db == "mongo":
        return sh(["docker", "exec", "st-it-mongo", "mongosh", "--quiet", "shop", "--eval", stmt])
    raise ValueError(db)


def check_all(checks):
    results = []
    for db, q, expected in checks:
        actual = query(db, q)
        results.append({"db": db, "query": q, "expected": expected, "actual": actual, "ok": actual == expected})
    return results


def poll(checks, timeout):
    deadline = time.time() + timeout
    results = check_all(checks)
    while not all(r["ok"] for r in results) and time.time() < deadline:
        time.sleep(3)
        results = check_all(checks)
    return results


def counters(log):
    text = open(log, errors="ignore").read() if os.path.exists(log) else ""
    read = re.findall(r"Total Read Count\s*:\s*(\d+)", text)
    write = re.findall(r"Total Write Count\s*:\s*(\d+)", text)
    cause = [line.strip()[:300] for line in text.splitlines() if line.startswith("Caused by")]
    return {"read": read[-1] if read else None, "write": write[-1] if write else None, "cause": cause[-1] if cause else None}


def run_batch(s, conf, log):
    start = time.time()
    try:
        code = sh(["docker", "exec", "st-it-runner", "bash", "-c",
                   "bash %s/bin/seatunnel.sh --config %s -m local > %s 2>&1" % (HOME, conf, log)], timeout=600)[0]
    except subprocess.TimeoutExpired:
        code = "timeout"
    return {"exit": code, "seconds": round(time.time() - start), **counters(log), "checks": check_all(s["checks"])}


def run_stream(s, conf, log):
    start = time.time()
    sh(["docker", "exec", "-d", "st-it-runner", "bash", "-c",
        "bash %s/bin/seatunnel.sh --config %s -m local > %s 2>&1" % (HOME, conf, log)])
    ready = poll(s["ready"], 180)
    checks = []
    if all(r["ok"] for r in ready):
        time.sleep(8)  # 等待进入增量阶段，避免 DML 落在快照阶段。
        for item in s["dml"]:
            execute(item)
        checks = poll(s["checks"], 150)
    alive = sh(["docker", "exec", "st-it-runner", "pgrep", "-f", conf])[0] == 0
    sh(["docker", "exec", "st-it-runner", "pkill", "-f", conf])
    time.sleep(3)
    return {"exit": "streaming-running" if alive else "streaming-exited", "seconds": round(time.time() - start),
            **counters(log), "ready": ready, "checks": checks}


def main():
    if sys.argv[1] == "write":
        os.makedirs(BASE + "/req", exist_ok=True)
        for s in SCENARIOS:
            with open("%s/req/%s.json" % (BASE, s["name"]), "w") as f:
                json.dump(s["request"], f, ensure_ascii=False, indent=2)
        print("written", len(SCENARIOS))
        return
    only = set(sys.argv[2].split(",")) if len(sys.argv) > 2 else None
    results = json.load(open(BASE + "/results.json")) if os.path.exists(BASE + "/results.json") else {}
    for s in SCENARIOS:
        if only and s["name"] not in only:
            continue
        conf = "%s/conf/%s.conf" % (BASE, s["name"])
        log = "%s/logs/%s.log" % (BASE, s["name"])
        if not os.path.exists(conf):
            results[s["name"]] = {"exit": "no-conf", "ok": False, "desc": s["desc"]}
            print(s["name"], "无 conf（编译失败）", flush=True)
            continue
        streaming = s["name"].startswith("r")
        r = run_stream(s, conf, log) if streaming else run_batch(s, conf, log)
        r["desc"] = s["desc"]
        r["ok"] = bool(r["checks"]) and all(c["ok"] for c in r["checks"])
        results[s["name"]] = r
        json.dump(results, open(BASE + "/results.json", "w"), ensure_ascii=False, indent=2)
        print("%-30s %-4s exit=%s %ss read=%s write=%s" % (s["name"], "通过" if r["ok"] else "失败", r["exit"], r["seconds"], r["read"], r["write"]), flush=True)
        for c in (r.get("ready") or []) + r["checks"]:
            if not c["ok"]:
                print("    期望 %s | 实际 %s | %s" % (c["expected"], c["actual"][:200], c["query"][:100]), flush=True)
        if not r["ok"] and r.get("cause"):
            print("    原因:", r["cause"], flush=True)


if __name__ == "__main__":
    main()
