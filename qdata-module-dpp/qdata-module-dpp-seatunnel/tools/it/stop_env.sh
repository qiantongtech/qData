#!/bin/bash
# 删除集成测试容器与网络；工作目录中的日志和结果保留。
docker ps -a --filter name=st-it- --format '{{.Names}}' | xargs -r docker rm -f
docker network rm st-net 2>/dev/null || true
