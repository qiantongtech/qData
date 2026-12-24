#!/bin/sh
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

set -e

DM_PATH=/home/dmdba/dmdbms
DM_DATA_DIR=/home/dmdba/data/DAMENG

INIT_SQL=/home/dmdba/initdata/init-qdata.sql
FIRST_RUN_FLAG=/var/run/qdata_init.done
PORT=${PORT_NUM:-5236}

# ---------- Check whether initialization has completed ----------
check_is_init() {
  if [ -d "${DM_DATA_DIR}" ]; then
    DATABASE_ALREADY_EXISTS=true
  fi
}

# ---------- Initialize the database ----------
db_init() {
  echo "[dm8] init db ..."
  mkdir -p "${DM_DATA_DIR}"
  chown -R dmdba "${DM_DATA_DIR}"
  cd "${DM_PATH}/bin"

  # Initialization parameters based on the original requirements
  INIT_ARGS="PATH=/home/dmdba/data DB_NAME=DAMENG PORT_NUM=${PORT} PAGE_SIZE=16 CHARSET=1 LENGTH_IN_CHAR=1 CASE_SENSITIVE=${CASE_SENSITIVE:-0}"

  if [ -n "${BUFFER:-}" ]; then
    INIT_ARGS="${INIT_ARGS} BUFFER=${BUFFER}"
  fi
  if [ -n "${SYSDBA_PWD}" ]; then
    INIT_ARGS="${INIT_ARGS} SYSDBA_PWD=${SYSDBA_PWD}"
  fi
  if [ -n "${SYSAUDITOR_PWD}" ]; then
    INIT_ARGS="${INIT_ARGS} SYSAUDITOR_PWD=${SYSAUDITOR_PWD}"
  fi

  echo "[dm8] dminit ${INIT_ARGS}"
  gosu dmdba "${DM_PATH}/bin/dminit" ${INIT_ARGS}
  echo "[dm8] db init done."
}

# ---------- Apply the BUFFER size (MB) from the environment to dm.ini ----------
# BUFFER is read when dmserver starts, so this also resizes an existing database
# without touching its data.
apply_buffer_config() {
  ini=$1
  [ -n "${BUFFER:-}" ] && [ -f "$ini" ] || return 0
  case "$BUFFER" in
    *[!0-9]*) echo "[dm8] WARN: BUFFER=${BUFFER} is not a number, keep dm.ini unchanged."; return 0 ;;
  esac
  echo "[dm8] set BUFFER/MAX_BUFFER=${BUFFER}M in ${ini}"
  gosu dmdba sed -i -E "s/^([[:space:]]*(MAX_)?BUFFER[[:space:]]*=[[:space:]]*)[0-9]+/\\1${BUFFER}/" "$ini" \
    || echo "[dm8] WARN: failed to update BUFFER in ${ini}."
}

# ---------- Wait for the dmserver TCP port using the legacy logic ----------
wait_dm_ready() {
  echo "[dm8] wait dmserver tcp on 127.0.0.1:${PORT} ..."

  i=0
  max=6000   # Wait for up to 6000 seconds

  while [ $i -lt $max ]; do
    # Use /dev/tcp to check port connectivity
    if (echo >"/dev/tcp/127.0.0.1/${PORT}") >/dev/null 2>&1; then
      echo "[dm8] dmserver tcp ready."
      return 0
    fi
    i=`expr $i + 1`
    sleep 1
  done

  echo "[dm8] WARN: dmserver tcp not ready after ${max}s, continue anyway."
  return 1
}

# ---------- Import init-qdata.sql on the first startup ----------
run_init_sql_once() {
  # Skip when the import has already run
  if [ -f "${FIRST_RUN_FLAG}" ]; then
    echo "[dm8] qdata init already done, skip."
    return 0
  fi

  # Skip the import when the SQL file is absent
  if [ ! -f "${INIT_SQL}" ]; then
    echo "[dm8] ${INIT_SQL} not found, skip qdata init."
    mkdir -p "$(dirname "${FIRST_RUN_FLAG}")"
    touch "${FIRST_RUN_FLAG}"
    return 0
  fi

  # Skip when required environment variables are missing
  if [ -z "${QDATA_USER}" ] || [ -z "${QDATA_PWD}" ] || [ -z "${SYSDBA_PWD}" ]; then
    echo "[dm8] QDATA_USER / QDATA_PWD / SYSDBA_PWD not set, skip qdata init."
    mkdir -p "$(dirname "${FIRST_RUN_FLAG}")"
    touch "${FIRST_RUN_FLAG}"
    return 0
  fi

  # Wait for service readiness using only the TCP port check
  wait_dm_ready

  echo "[dm8] start create business user and import init-qdata.sql ..."

  # Temporarily disable set -e so errors such as an existing user do not stop the container
  set +e

  # 1) Create the application user and grant permissions as SYSDBA
  gosu dmdba "${DM_PATH}/bin/disql" "SYSDBA/${SYSDBA_PWD}@127.0.0.1:${PORT}" <<EOF
create user "${QDATA_USER}" identified by "${QDATA_PWD}" hash with SHA512 salt;
grant "PUBLIC","SOI","DBA" to "${QDATA_USER}";
commit;
EOF

  # 2) Run the initialization script as the application user
  gosu dmdba "${DM_PATH}/bin/disql" "${QDATA_USER}/${QDATA_PWD}@127.0.0.1:${PORT}" <<EOF
set define off;
set CHAR_CODE UTF8;
\`${INIT_SQL}
set define on;
EOF

  # Restore set -e
  set -e

  mkdir -p "$(dirname "${FIRST_RUN_FLAG}")"
  touch "${FIRST_RUN_FLAG}"
  echo "[dm8] qdata init finished."
}

# ---------- Main flow ----------

check_is_init
if [ -z "${DATABASE_ALREADY_EXISTS}" ]; then
  db_init
else
  echo "[dm8] db already exists, skip dminit."
fi

apply_buffer_config "${DM_DATA_DIR}/dm.ini"

# Install the service (including the DmAPService brace fix from the original script)
if [ ! -f "${DM_PATH}/bin/DmAPService" ]; then
  "${DM_PATH}/script/root/dm_service_installer.sh" -s "${DM_PATH}/bin/DmAPService"
fi

if [ ! -f "${DM_PATH}/bin/DmServiceDMSERVER" ]; then
  "${DM_PATH}/script/root/dm_service_installer.sh" -t dmserver -p "DMSERVER" -dm_ini "${DM_DATA_DIR}/dm.ini"
fi

# Start the service
gosu dmdba "${DM_PATH}/bin/DmAPService" start
gosu dmdba "${DM_PATH}/bin/DmServiceDMSERVER" start

# Run the first import task in the background without blocking the main process
run_init_sql_once &

# Keep the container in the foreground by tailing the log as in the original script
exec gosu dmdba tail -f /home/dmdba/dmdbms/log/DmServiceDMSERVER.log
