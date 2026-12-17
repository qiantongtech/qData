#!/bin/bash
# 全量回归：构建类路径 → 编译 ItGen → 生成 conf → 全部 --check → 运行场景并核对数据。
# 用法：run_all.sh [场景名,...]；省略场景名时运行全部，并先执行 setup.sh 重置数据。
set -eu
source "$(dirname "$0")/env.sh"
ONLY="${1:-}"
cd "$REPO_DIR"

if [ -z "$ONLY" ]; then
  "$IT_DIR/setup.sh" > "$IT_WORK/setup.log" 2>&1
  tail -1 "$IT_WORK/setup.log"
fi

# 生成器使用 DAG 编译器和业务层数据源解析器，类路径取 biz 模块的完整依赖。
mvn $MVN_ARGS -q -pl qdata-module-dpp/qdata-module-dpp-biz -am test-compile dependency:build-classpath \
  -Dmdep.outputFile="$IT_WORK/classpath.txt" -Dmdep.includeScope=test > "$IT_WORK/build.log" 2>&1 \
  || { echo "构建失败，见 $IT_WORK/build.log"; exit 1; }
CP="$MODULE_DIR/target/classes:$REPO_DIR/qdata-module-dpp/qdata-module-dpp-biz/target/classes:$(cat "$IT_WORK/classpath.txt")"
mkdir -p "$IT_WORK/gen" "$IT_WORK/req" "$IT_WORK/conf" "$IT_WORK/logs"
javac -nowarn -encoding UTF-8 -cp "$CP" -d "$IT_WORK/gen" "$IT_DIR/ItGen.java"

find "$IT_WORK/req" "$IT_WORK/conf" -type f -delete
[ -z "$ONLY" ] && rm -f "$IT_WORK/results.json"
python3 -I "$IT_DIR/harness.py" write
java -cp "$IT_WORK/gen:$CP" ItGen "$IT_WORK/req" "$IT_WORK/conf" 2>&1 | grep -v SLF4J > "$IT_WORK/compile.tsv" || true
echo "编译: $(awk -F'\t' '{print $2}' "$IT_WORK/compile.tsv" | sort | uniq -c | tr '\n' ' ')"
awk -F'\t' '$2!="true"{print "  " $1 ": " $4}' "$IT_WORK/compile.tsv"

docker exec -e IT_WORK="$IT_WORK" -e ST_RUN_HOME="$ST_RUN_HOME" st-it-runner bash -c \
  'cd "$IT_WORK" && for f in conf/*.conf; do n=$(basename $f .conf); bash "$ST_RUN_HOME/bin/seatunnel.sh" --config $f --check > logs/check_$n.log 2>&1; echo "$n $?"; done' \
  > "$IT_WORK/check.txt"
echo "--check: $(awk '{print $2}' "$IT_WORK/check.txt" | sort | uniq -c | tr '\n' ' ')"
awk '$2!=0{print "  未通过: " $1}' "$IT_WORK/check.txt"

python3 -I "$IT_DIR/harness.py" run ${ONLY:+"$ONLY"}
