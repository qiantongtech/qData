@echo off
@rem This file is part of qData.
@rem
@rem Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
@rem
@rem Use, reproduction, modification, and distribution of this file are
@rem subject to the terms of the LICENSE file in the project root directory.
@rem
@rem For both commercial and non-commercial use, you must comply with the
@rem requirements in LICENSE to retain the qData logo, copyright notices,
@rem license notices, and attribution information. Any removal, concealment,
@rem obscuring, replacement, or modification of such marks or notices requires
@rem a separate commercial license obtained in advance from
@rem Jiangsu Qiantong Technology Co., Ltd.
@rem
@rem When reproducing, modifying, or distributing this file or derivative
@rem source code, you must retain this file header notice in its entirety.
@rem
@rem This notice is a summary of the license terms. The LICENSE file governs
@rem the specific rights and obligations.
@rem
@rem Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

REM =============================================================================
REM qData Full-Mode Docker Launcher
REM
REM Purpose:
REM   Validates the local Docker environment and deployment package, initializes
REM   the configured database, and starts the complete qData service stack.
REM
REM Usage:
REM   Run start-all.bat from Command Prompt or double-click it in File Explorer.
REM   Add --demo to start the demo databases and initialize Doris.
REM
REM Requirements:
REM   Windows with Docker Desktop in Linux Containers mode and Docker Compose v2.
REM =============================================================================

REM Initialize the command environment and resolve all relative paths from this file.
setlocal EnableExtensions DisableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0" || goto :failed
set "QDATA_LAUNCHER=%~f0"

REM Define the deployment profile, project identity, and environment file.
set "QDATA_MODE=all"
set "QDATA_PROJECT=qdata"
set "QDATA_ENV=.env"
set "QDATA_EXIT_CODE=0"
set "QDATA_DEMO_ARGS="
if /i "%~1"=="--demo" set "QDATA_DEMO_ARGS=--profile demo"

REM Display the launcher banner before beginning the main workflow.
echo ========================================
echo qData 完整版一键启动
echo ========================================

REM Run all preflight checks before pulling images or creating containers.
call :prepare
if errorlevel 1 goto :failed

REM Pull all images required by the full deployment profile.
call :pull_images
if errorlevel 1 goto :failed

REM Remove the Neo4j container left by earlier releases; qData no longer uses it.
for /f "usebackq delims=" %%I in (`docker ps -aq --filter "label=com.docker.compose.project=%QDATA_PROJECT%" --filter "label=com.docker.compose.service=neo4j" 2^>nul`) do docker rm -f "%%I" >nul 2>&1

REM Initialize the selected database schema and wait for database readiness.
echo [信息] 正在初始化数据库...
call :compose_up schema 1200
if errorlevel 1 (
echo [错误] 数据库初始化失败。
    goto :failed
)

REM Start the complete qData application and scheduler stack.
echo [信息] 正在启动 qData 完整模式...
call :compose_up "%QDATA_MODE%" 1800
if errorlevel 1 (
echo [错误] qData 完整模式启动失败。
    goto :failed
)

if defined QDATA_DEMO_ARGS (
    call :start_demo
    if errorlevel 1 goto :failed
)

REM Report container status and print service access credentials.
docker compose --env-file "%QDATA_ENV%" -p "%QDATA_PROJECT%" -f "%QDATA_COMPOSE%" --profile "%QDATA_MODE%" %QDATA_DEMO_ARGS% ps
echo.
echo [成功] qData 完整模式已启动。
echo.
echo qData 数据中台
if not "%QDATA_WEB_PORT%"=="-" echo qData 地址：http://localhost:%QDATA_WEB_PORT%
echo 账号：admin
echo 密码：qData123
echo.
echo 调度器 DolphinScheduler
if not "%QDATA_SCHEDULER_PORT%"=="-" echo 访问地址：http://localhost:%QDATA_SCHEDULER_PORT%/dolphinscheduler/ui/home
echo 账号：admin
echo 密码：dolphinscheduler123
goto :finished

REM Prepare the host and deployment configuration for a full-mode startup.
:prepare
REM Confirm that Docker is installed and its daemon is reachable.
where docker >nul 2>&1
if errorlevel 1 (
echo [错误] 未安装 Docker，请先安装 Docker Desktop。
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
echo [错误] Docker Desktop 未启动或当前无法访问。
    exit /b 1
)

REM Require Linux Containers mode because all qData images target Linux.
for /f "usebackq delims=" %%O in (`docker info --format "{{.OSType}}" 2^>nul`) do set "QDATA_OS_TYPE=%%O"
if /i not "%QDATA_OS_TYPE%"=="linux" (
echo [错误] Docker Desktop 必须切换到 Linux Containers 模式。
    exit /b 1
)

REM Require the Docker Compose v2 command used by this deployment package.
docker compose version >nul 2>&1
if errorlevel 1 (
echo [错误] 需要安装 Docker Compose v2。
    exit /b 1
)

REM Verify that Docker Desktop has enough CPU and memory for full mode.
call :check_resources
if errorlevel 1 exit /b 1

REM Create the active environment file from the example when it does not exist.
if not exist "%QDATA_ENV%" (
    if not exist ".env.example" (
echo [错误] 缺少 .env 和 .env.example 文件。
        exit /b 1
    )
    copy /y ".env.example" "%QDATA_ENV%" >nul
    if errorlevel 1 exit /b 1
echo [信息] 已根据 .env.example 创建 .env。
)

REM Select the matching database and verify the files mounted by its services.
set "QDATA_DB_TYPE="
for /f "tokens=1,* delims==" %%A in ('findstr /B /I "DB_TYPE=" "%QDATA_ENV%"') do set "QDATA_DB_TYPE=%%~B"
if not defined QDATA_DB_TYPE set "QDATA_DB_TYPE=dm8"
if /i "%QDATA_DB_TYPE%"=="dm8" (
    set "QDATA_COMPOSE=docker-compose.yml"
    set "QDATA_DB_FILES=database\dm8\init-qdata.sql database\dm8\entrypoint.sh database\dm8\entrypoint-arm64.sh"
) else if /i "%QDATA_DB_TYPE%"=="mysql" (
    set "QDATA_COMPOSE=docker-compose-mysql.yml"
    set "QDATA_DB_FILES=database\mysql\init\init.sql database\mysql\conf.d\my.cnf"
) else (
    echo [错误] .env 中 DB_TYPE 无效，只能使用 dm8 或 mysql。
    exit /b 1
)
set "QDATA_DEMO_FILES="
if defined QDATA_DEMO_ARGS set "QDATA_DEMO_FILES=demo\doris\fe.conf demo\doris\mysql-with-password.sh demo\doris\init-demo.sh demo\doris\init.sql demo\mysql\init\init.sql demo\oracle\seed.sql demo\dm8\init-qdata.sql demo\dm8\entrypoint.sh demo\dm8\entrypoint-arm64.sh"
set "QDATA_REQUIRED_FILES=qdata-ui\nginx.conf qdata-ui\sites\qdata.conf"
set "QDATA_REQUIRED_FILES=%QDATA_REQUIRED_FILES% qdata-server\application-prod.yml qdata-service-quality\application-prod.yml qdata-service-ai\application-prod.yml"
set "QDATA_REQUIRED_FILES=%QDATA_REQUIRED_FILES% dolphinscheduler\sql\dolphinscheduler_dump.sql dolphinscheduler\jvm_args_env.sh"
set "QDATA_REQUIRED_FILES=%QDATA_REQUIRED_FILES% seatunnel\config\log4j2.properties seatunnel\config\jvm_client_options seatunnel\config\hazelcast-client.yaml seatunnel\config\seatunnel-env.sh"
for %%F in (%QDATA_COMPOSE% %QDATA_DB_FILES% %QDATA_DEMO_FILES% %QDATA_REQUIRED_FILES%) do (
    if not exist "%%F" (
        echo [错误] 部署包不完整：缺少 %%F。
        exit /b 1
    )
    if exist "%%F\" (
        echo [错误] %%F 是目录，部署包需要同名文件。
        exit /b 1
    )
)

call :check_ports
if errorlevel 1 exit /b 1
call :check_network_subnet
if errorlevel 1 exit /b 1

echo [信息] 数据库：%QDATA_DB_TYPE%
echo [信息] Compose 文件：%QDATA_COMPOSE%
echo [信息] 部署包、端口和 Docker 网段检查通过。
exit /b 0

REM Run the embedded PowerShell check below the final batch exit.
:check_ports
set "QDATA_WEB_PORT="
set "QDATA_SUBNET="
for /f "usebackq tokens=1-4" %%A in (`powershell -NoProfile -Command "$code = (Get-Content -LiteralPath $env:QDATA_LAUNCHER -Raw -Encoding UTF8) -split '(?m)^:port_check_script\r?$', 2; Invoke-Command -ScriptBlock ([scriptblock]::Create($code[1]))"`) do (
    set "QDATA_WEB_PORT=%%A"
    set "QDATA_SCHEDULER_PORT=%%B"
    set "QDATA_NETWORK=%%C"
    set "QDATA_SUBNET=%%D"
)
if not defined QDATA_WEB_PORT exit /b 1
exit /b 0

REM Probe the configured subnet unless the project already owns the network.
:check_network_subnet
if not defined QDATA_SUBNET exit /b 0
for /f "usebackq delims=" %%N in (`docker network ls --filter "label=com.docker.compose.project=%QDATA_PROJECT%" --filter "label=com.docker.compose.network=qdatanet" --format "{{.Names}}"`) do if "%%N"=="%QDATA_NETWORK%" exit /b 0
set "QDATA_NETWORK_CHECK=%QDATA_PROJECT%_subnet_check_%RANDOM%"
docker network create --driver bridge --subnet "%QDATA_SUBNET%" "%QDATA_NETWORK_CHECK%" >nul 2>&1
if errorlevel 1 (
    echo [错误] 无法分配 qData 网段 %QDATA_SUBNET%，请检查 Docker 网络冲突。
    exit /b 1
)
docker network rm "%QDATA_NETWORK_CHECK%" >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 网段预检网络清理失败：%QDATA_NETWORK_CHECK%
    exit /b 1
)
exit /b 0

REM Check Docker resource allocations against the full-mode recommendations.
:check_resources
REM Define minimum resources and clear values populated from Docker Desktop.
set "QDATA_MIN_CPU=8"
set "QDATA_MIN_MEMORY_GB=14"
set "QDATA_CPU="
set "QDATA_MEMORY_GB="

REM Read the CPU count and convert the Docker memory allocation to whole gigabytes.
for /f "usebackq delims=" %%O in (`docker info --format "{{.NCPU}}" 2^>nul`) do set "QDATA_CPU=%%O"
for /f "usebackq delims=" %%O in (`powershell -NoProfile -Command "[math]::Floor([double](docker info --format '{{.MemTotal}}') / 1GB)" 2^>nul`) do set "QDATA_MEMORY_GB=%%O"

if not defined QDATA_CPU (
echo [错误] 无法读取 Docker CPU 资源。
    exit /b 1
)
if not defined QDATA_MEMORY_GB (
echo [错误] 无法读取 Docker 内存资源。
    exit /b 1
)

REM Compare the detected allocations with the full-mode minimums.
set "QDATA_RESOURCE_INSUFFICIENT=0"
if %QDATA_CPU% LSS %QDATA_MIN_CPU% set "QDATA_RESOURCE_INSUFFICIENT=1"
if %QDATA_MEMORY_GB% LSS %QDATA_MIN_MEMORY_GB% set "QDATA_RESOURCE_INSUFFICIENT=1"

REM Require explicit user confirmation before starting with insufficient resources.
if "%QDATA_RESOURCE_INSUFFICIENT%"=="1" (
    echo [警告] Docker 可用资源不足：当前 %QDATA_CPU%CPU/%QDATA_MEMORY_GB%GB，完整模式最低建议 %QDATA_MIN_CPU%CPU/%QDATA_MIN_MEMORY_GB%GB。
    choice /C YN /N /M "是否仍要强制启动？[Y/N] "
    if errorlevel 2 (
        echo [信息] 已取消启动。
        exit /b 1
    )
    echo [警告] 已选择强制启动，请自行承担资源不足导致的运行风险。
) else (
    echo [信息] 资源检查通过，Docker 当前可用 %QDATA_CPU%CPU/%QDATA_MEMORY_GB%GB，完整模式最低建议 %QDATA_MIN_CPU%CPU/%QDATA_MIN_MEMORY_GB%GB。
)
exit /b 0

REM Pull full-mode images with bounded retries for transient registry failures.
:pull_images
set "QDATA_PULL_ATTEMPT=1"
REM Retry the same pull operation up to three times before returning failure.
:pull_retry
echo [信息] 正在拉取镜像（第 %QDATA_PULL_ATTEMPT%/3 次）...
docker compose --progress auto --env-file "%QDATA_ENV%" -p "%QDATA_PROJECT%" -f "%QDATA_COMPOSE%" --profile "%QDATA_MODE%" %QDATA_DEMO_ARGS% pull
if not errorlevel 1 (
    echo [信息] 镜像准备完成。
    exit /b 0
)
if "%QDATA_PULL_ATTEMPT%"=="3" (
echo [错误] 镜像拉取失败，请检查 DNS、代理、镜像仓库权限；中国大陆网络可配置 Docker 镜像加速地址。
    exit /b 1
)
set /a QDATA_PULL_ATTEMPT+=1
timeout /t 5 /nobreak >nul
goto :pull_retry

REM Resume a Compose startup after a temporarily unhealthy dependency recovers.
:compose_up
set "QDATA_START_PROFILE=%~1"
set "QDATA_WAIT_SECONDS=%~2"
powershell -NoProfile -Command "$code = (Get-Content -LiteralPath $env:QDATA_LAUNCHER -Raw -Encoding UTF8) -split '(?m)^:(?:compose_up_script|port_check_script)\r?$', 3; & ([scriptblock]::Create($code[1]))"
exit /b %errorlevel%

REM Start the demo profile and run the shared Doris initialization inside the BE container.
:start_demo
echo [信息] 正在启动演示数据库...
call :compose_up demo 1200
if errorlevel 1 (
    echo [错误] 演示数据库启动失败。
    exit /b 1
)
docker compose --env-file "%QDATA_ENV%" -p "%QDATA_PROJECT%" -f "%QDATA_COMPOSE%" --profile demo exec -T be bash /opt/qdata/doris/init-demo.sh
if errorlevel 1 (
    echo [错误] Doris 演示数据初始化失败。
    exit /b 1
)
exit /b 0

REM Convert any workflow failure into a non-zero process exit code.
:failed
set "QDATA_EXIT_CODE=1"
echo.
echo qData 启动失败，请查看上方错误信息。

REM Pause for interactive launchers and return the final workflow result.
:finished
echo.
pause
exit /b %QDATA_EXIT_CODE%

:compose_up_script
# Keep Compose's dependency checks. A detached container can become healthy after Compose returns.
$compose = @('compose', '--ansi', 'never', '--progress', 'plain',
    '--env-file', $env:QDATA_ENV, '-p', $env:QDATA_PROJECT,
    '-f', $env:QDATA_COMPOSE, '--profile', $env:QDATA_START_PROFILE)
$timeout = [int]$env:QDATA_WAIT_SECONDS
$clock = [Diagnostics.Stopwatch]::StartNew()
$waitingFor = $null

while ($clock.Elapsed.TotalSeconds -lt $timeout) {
    if ($waitingFor) {
        $state = docker container inspect --format '{{.State.Status}} {{if .State.Health}}{{.State.Health.Status}}{{end}}' $waitingFor
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        if ($state -match '^(exited|dead)\b') {
            Write-Host ('[错误] 容器 {0} 已退出，状态为 {1}。' -f $waitingFor, $state.Trim())
            exit 1
        }
        if ($state -ne 'running healthy') {
            $sleepMilliseconds = [Math]::Min(5000, [Math]::Max(0, ($timeout - $clock.Elapsed.TotalSeconds) * 1000))
            Start-Sleep -Milliseconds ([int]$sleepMilliseconds)
            continue
        }
        Write-Host ('[信息] 容器 {0} 已通过健康检查，继续启动。' -f $waitingFor)
    }

    $remainingSeconds = [int][Math]::Ceiling($timeout - $clock.Elapsed.TotalSeconds)
    if ($remainingSeconds -le 0) { break }
    $waitingFor = $null
    docker @compose up -d --wait --wait-timeout $remainingSeconds 2>&1 | ForEach-Object {
        $line = $_.ToString()
        if ($line -match '\bcontainer ([a-zA-Z0-9][a-zA-Z0-9_.-]*) is unhealthy\b') {
            $waitingFor = $Matches[1]
        }
        Write-Host $line
    }
    $composeExitCode = $LASTEXITCODE
    if ($composeExitCode -eq 0 -or !$waitingFor) { exit $composeExitCode }

    Write-Host ('[信息] 容器 {0} 暂未通过健康检查，等待恢复后继续启动。' -f $waitingFor)
}

Write-Host ('[错误] 等待 {0} 模式就绪已超过 {1} 秒。' -f $env:QDATA_START_PROFILE, $timeout)
docker @compose ps -a
exit 1

:port_check_script
# Resolve the profile once and validate its published TCP ports.
$ErrorActionPreference = 'Stop'
$profiles = @('--profile', $env:QDATA_MODE)
if ($env:QDATA_DEMO_ARGS) { $profiles += @('--profile', 'demo') }
$json = docker compose --env-file $env:QDATA_ENV -p $env:QDATA_PROJECT -f $env:QDATA_COMPOSE @profiles config --format json
if ($LASTEXITCODE) { throw 'Compose 配置校验失败，请使用 Docker Compose 2.20.2 或更高版本。' }
$config = ConvertFrom-Json -InputObject ($json -join [Environment]::NewLine)

$ports = @{}
$webPort = '-'
$schedulerPort = '-'
foreach ($service in $config.services.PSObject.Properties) {
    foreach ($mapping in $service.Value.ports) {
        if ($mapping.protocol -in @('udp', 'sctp') -or $mapping.published -notmatch '^\d+$') { continue }
        $port = [int]$mapping.published
        if ($ports.ContainsKey($port)) {
            throw ('端口 {0} 同时分配给 {1} 和 {2}。' -f $port, $ports[$port], $service.Name)
        }
        $ports[$port] = $service.Name
        if ($service.Name -eq 'qdata-ui' -and $webPort -eq '-') { $webPort = $port }
        if ($service.Name -in @('dolphinscheduler-api', 'dolphinscheduler-standalone-server') -and $mapping.target -eq 12345) {
            $schedulerPort = $port
        }
    }
}

# Compare against actual host bindings, including containers running in Docker Desktop.
$reusablePorts = @{}
$containerIds = docker ps -q
if ($LASTEXITCODE) { throw '无法查询正在运行的容器。' }
if ($containerIds) {
    $json = docker inspect --type container $containerIds
    if ($LASTEXITCODE) { throw '无法查询容器端口。' }
    foreach ($container in (ConvertFrom-Json -InputObject ($json -join [Environment]::NewLine))) {
        foreach ($mapping in $container.NetworkSettings.Ports.PSObject.Properties) {
            if ($mapping.Name -notlike '*/tcp') { continue }
            foreach ($binding in $mapping.Value) {
                $port = [int]$binding.HostPort
                if (!$ports.ContainsKey($port)) { continue }
                $labels = $container.Config.Labels
                if ($labels.'com.docker.compose.project' -ne $env:QDATA_PROJECT -or $labels.'com.docker.compose.service' -ne $ports[$port]) {
                    throw ('{0} 需要的端口 {1} 已被容器 {2} 占用。' -f $ports[$port], $port, $container.Name.TrimStart('/'))
                }
                $reusablePorts[$port] = $true
            }
        }
    }
}

$hostListeners = [System.Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()
foreach ($listener in $hostListeners) {
    $port = $listener.Port
    if ($ports.ContainsKey($port) -and !$reusablePorts.ContainsKey($port)) {
        throw ('{0} 需要的端口 {1} 已被宿主机进程占用。' -f $ports[$port], $port)
    }
}

$network = $config.networks.qdatanet
$subnet = $network.ipam.config.subnet | Select-Object -First 1
'{0} {1} {2} {3}' -f $webPort, $schedulerPort, $network.name, $subnet
