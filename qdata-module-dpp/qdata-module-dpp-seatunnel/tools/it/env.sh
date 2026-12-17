#!/bin/bash
# 集成测试的公共配置，由其他脚本 source。可通过同名环境变量覆盖。

# SeaTunnel 3.0.0 发行包目录（必填）；运行容器以只读方式挂载，不会写入。
: "${SEATUNNEL_HOME:?请设置 SEATUNNEL_HOME 为 SeaTunnel 3.0.0 发行包目录}"
SEATUNNEL_HOME="$(cd "$SEATUNNEL_HOME" && pwd)"

IT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MODULE_DIR="$(cd "$IT_DIR/../.." && pwd)"
REPO_DIR="$(cd "$MODULE_DIR/../.." && pwd)"

# 工作目录：请求、conf、日志、运行目录、文件读写样例和结果都放在这里。
# 运行容器按相同路径挂载，必须位于 Docker 可共享的目录下。
IT_WORK="${IT_WORK:-$MODULE_DIR/target/it}"
mkdir -p "$IT_WORK"
IT_WORK="$(cd "$IT_WORK" && pwd)"
# 运行目录：bin/config 为副本，lib 放驱动，其余目录链接到只读发行包。
ST_RUN_HOME="$IT_WORK/seatunnel-home"

# 镜像：平台内部仓库的镜像可通过 IMAGE_REGISTRY 替换。
IMAGE_REGISTRY="${IMAGE_REGISTRY:-crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji}"

# 发行包未自带的 JDBC 驱动，从本地 Maven 仓库复制。
M2_REPO="${M2_REPO:-$HOME/.m2/repository}"
DRIVER_JARS=(
  "$M2_REPO/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar"
  "$M2_REPO/com/oracle/ojdbc/ojdbc8/19.3.0.0/ojdbc8-19.3.0.0.jar"
  "$M2_REPO/com/dameng/DmJdbcDriver18/8.1.3.62/DmJdbcDriver18-8.1.3.62.jar"
)

# Maven 参数，默认离线构建。
MVN_ARGS="${MVN_ARGS:--o}"

export SEATUNNEL_HOME IT_DIR MODULE_DIR REPO_DIR IT_WORK ST_RUN_HOME
