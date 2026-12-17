#!/bin/bash
# 启动集成测试环境：st-net 网络、10 种数据库容器及 SeaTunnel 运行容器。
set -eu
source "$(dirname "$0")/env.sh"
R="$IMAGE_REGISTRY"

docker network inspect st-net >/dev/null 2>&1 || docker network create --subnet 172.30.0.0/16 st-net >/dev/null
run() { docker run -d --network st-net "$@" >/dev/null && echo "started ${1#--name=}"; }
run --name=st-it-mysql --ip 172.30.0.10 -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=shop mysql:8.0 \
    --server-id=1 --log-bin=mysql-bin --binlog-format=ROW --default-authentication-plugin=mysql_native_password
run --name=st-it-mysql57 --ip 172.30.0.11 -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=legacy mysql:5.7
run --name=st-it-pg --ip 172.30.0.12 -e POSTGRESQL_PASSWORD=pg123 -e POSTGRESQL_DATABASE=shop -e POSTGRESQL_WAL_LEVEL=logical "$R/postgresql:15.2.0"
run --name=st-it-kafka --ip 172.30.0.13 -e KAFKA_CFG_NODE_ID=0 -e KAFKA_CFG_PROCESS_ROLES=controller,broker \
    -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://st-it-kafka:9092 \
    -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=0@st-it-kafka:9093 -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER \
    -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT -e KAFKA_CFG_AUTO_CREATE_TOPICS_ENABLE=true bitnami/kafka:3.6
run --name=st-it-mongo --ip 172.30.0.14 "$R/mongo:8.2" --replSet rs0 --bind_ip_all
run --name=st-it-redis --ip 172.30.0.15 redis:6-alpine
run --name=st-it-starrocks --ip 172.30.0.17 starrocks/allin1-ubuntu:4.1-latest
run --name=st-it-dm8 --ip 172.30.0.18 "$R/dm8:mixed"
run --name=st-it-oracle --ip 172.30.0.19 --platform linux/amd64 wnameless/oracle-xe-11g-r2:latest
# Doris FE/BE 需要固定 IP。
run --name=st-it-doris-fe --ip 172.30.0.20 -e FE_SERVERS="fe1:172.30.0.20:9010" -e FE_ID=1 apache/doris:fe-2.1.8
run --name=st-it-doris-be --ip 172.30.0.21 -e FE_SERVERS="fe1:172.30.0.20:9010" -e BE_ADDR="172.30.0.21:9050" -e SKIP_CHECK_ULIMIT=true apache/doris:be-2.1.8

# 运行目录：只复制 bin/config 并追加 Oracle 11g 所需的时区参数，发行包本身不修改。
rm -rf "$ST_RUN_HOME"; mkdir -p "$ST_RUN_HOME/lib"
cp -R "$SEATUNNEL_HOME/bin" "$SEATUNNEL_HOME/config" "$ST_RUN_HOME/"
for d in starter connectors plugins cli; do [ -e "$SEATUNNEL_HOME/$d" ] && ln -s "$SEATUNNEL_HOME/$d" "$ST_RUN_HOME/$d"; done
for j in "$SEATUNNEL_HOME"/lib/*; do ln -s "$j" "$ST_RUN_HOME/lib/"; done
printf '\n-Doracle.jdbc.timezoneAsRegion=false\n' >> "$ST_RUN_HOME/config/jvm_client_options"
cp "${DRIVER_JARS[@]}" "$ST_RUN_HOME/lib/"

# SeaTunnel 在网络内运行，Doris/StarRocks 的 Stream Load 重定向地址才可访问。工作目录与发行包按原路径挂载。
docker run -d --name st-it-runner --network st-net --ip 172.30.0.50 \
  --mount "type=bind,source=$SEATUNNEL_HOME,target=$SEATUNNEL_HOME,readonly" \
  --mount "type=bind,source=$IT_WORK,target=$IT_WORK" \
  "$R/eclipse-temurin:8-jdk-python" sleep infinity >/dev/null && echo "started st-it-runner"

echo "等待 MongoDB 启动并初始化副本集..."
for i in $(seq 1 60); do
  docker exec st-it-mongo mongosh --quiet --eval 'db.runCommand({ping:1}).ok' >/dev/null 2>&1 && break; sleep 2
done
docker exec st-it-mongo mongosh --quiet --eval \
  'try { rs.status().ok } catch (e) { rs.initiate({_id:"rs0",members:[{_id:0,host:"st-it-mongo:27017"}]}).ok }'
echo "环境已启动。各数据库完全就绪约需 1～3 分钟（Oracle 为 amd64 模拟运行，最慢），之后执行 run_all.sh。"
