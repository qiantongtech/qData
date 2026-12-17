#!/usr/bin/env bash

# This file is part of qData.
#
# Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
#
# Use, reproduction, modification, and distribution of this file are
# subject to the terms of the LICENSE file in the project root directory.
#
# For both commercial and non-commercial use, you must comply with the
# requirements in LICENSE to retain the qData logo, copyright notices,
# license notices, and attribution information. Any removal, concealment,
# obscuring, replacement, or modification of such marks or notices requires
# a separate commercial license obtained in advance from
# Jiangsu Qiantong Technology Co., Ltd.
#
# When reproducing, modifying, or distributing this file or derivative
# source code, you must retain this file header notice in its entirety.
#
# This notice is a summary of the license terms. The LICENSE file governs
# the specific rights and obligations.
#
# Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

set -euo pipefail

readonly init_sql=/opt/qdata/doris/init.sql
readonly storage_dir=/opt/apache-doris/be/storage
readonly pending="$storage_dir/.qdata-demo-init.pending"
readonly complete="$storage_dir/.qdata-demo-init.complete"

if [[ ! -s "$init_sql" ]]; then
    echo 'Doris 初始化文件 demo/doris/init.sql 缺失或为空。' >&2
    exit 1
fi

doris_mysql() {
    /usr/local/sbin/mysql --host=fe --port=9030 --user=root --connect-timeout=2 \
        --default-character-set=utf8mb4 "$@"
}

# Run at most one import at a time and keep its state alongside the BE data.
exec 9>"$storage_dir/.qdata-demo-init.lock"
if ! flock --wait 300 9; then
    echo '等待正在执行的 Doris 初始化超时。' >&2
    exit 1
fi

echo '正在等待 Doris FE 和 BE 就绪...'
deadline=$((SECONDS + 300))
while :; do
    if backends=$(doris_mysql --batch --execute='SHOW BACKENDS' 2>&1) &&
        awk -F '\t' '
            $1 == "BackendId" {
                for (column = 1; column <= NF; column++) {
                    if ($column == "Alive") alive = column
                    if ($column == "SystemDecommissioned") decommissioned = column
                }
                next
            }
            alive && decommissioned && $alive == "true" && $decommissioned == "false" { ready = 1 }
            END { exit !ready }
        ' <<<"$backends"; then
        break
    fi
    if (( SECONDS >= deadline )); then
        printf '%s\n' '等待 Doris FE 或 BE 就绪超时。' "$backends" >&2
        exit 1
    fi
    sleep 2
done

if [[ -f "$complete" ]]; then
    echo 'Doris 演示数据已初始化，跳过导入。'
    exit 0
fi

# The dump drops tables. Preserve existing demo databases from manual deployments.
if [[ ! -f "$pending" ]]; then
    databases=$(doris_mysql --batch --skip-column-names --execute='SHOW DATABASES')
    if grep -Eiq '^(RIVER_WATER|ADS|DIM|DWD|DWS|ODS)$' <<<"$databases"; then
        echo 'Doris 已有演示库，已保留现有数据并跳过导入。'
        exit 0
    fi
    touch "$pending"
fi

echo '正在导入 Doris 演示数据...'
# Allow retries after a partial import by spelling out IF NOT EXISTS in the dump.
sed 's@^CREATE DATABASE /\*!32312 IF NOT EXISTS\*/ @CREATE DATABASE IF NOT EXISTS @' "$init_sql" |
    doris_mysql --batch
mv "$pending" "$complete"
echo 'Doris 演示数据初始化完成。'
