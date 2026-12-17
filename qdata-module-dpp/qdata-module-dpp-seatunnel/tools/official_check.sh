#!/usr/bin/env bash
# 用 Apache SeaTunnel 3.0.0 官方发行包的 --check（静态校验，不提交作业）逐个校验 conf 文件。
#
# 用法：tools/official_check.sh <SEATUNNEL_HOME> <conf 文件或目录>...
#   SEATUNNEL_HOME：解压后的 apache-seatunnel-3.0.0（官方下载：https://seatunnel.apache.org/download），
#                   connectors 目录需放入要校验的插件 jar（bin/install-plugin.sh 或从 Maven Central 下载）。
# 输出：每个文件一行 PASS/FAIL 及失败原因，最后输出汇总；有失败时退出码为 1。
set -u
if [ $# -lt 2 ]; then
  echo "Usage: $0 <SEATUNNEL_HOME> <conf-file-or-dir>..." >&2
  exit 2
fi
home="$1"; shift
pass=0; fail=0
files=()
for target in "$@"; do
  if [ -d "$target" ]; then
    while IFS= read -r f; do files+=("$f"); done < <(find "$target" -name '*.conf' | sort)
  else
    files+=("$target")
  fi
done
for f in "${files[@]}"; do
  out=$("$home/bin/seatunnel.sh" --config "$f" --check 2>&1)
  if [ $? -eq 0 ]; then
    pass=$((pass + 1)); echo "PASS  $f"
  else
    fail=$((fail + 1)); echo "FAIL  $f"
    echo "$out" | grep -m1 -o 'Reason:.*' | cut -c1-400 | sed 's/^/      /'
  fi
done
echo "official --check: ${pass} passed, ${fail} failed"
[ "$fail" -eq 0 ]
