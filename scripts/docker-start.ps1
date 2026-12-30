# 一键构建并启动 Docker 部署（PostgreSQL + 后端 + 前端）
# 前置：已安装并启动 Docker Desktop
# 用法：powershell -ExecutionPolicy Bypass -File scripts\docker-start.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$installer = Join-Path $env:USERPROFILE '.local\share\campuswork\downloads\Docker Desktop Installer.exe'

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Output '未检测到 docker 命令，请先安装并启动 Docker Desktop。'
    Write-Output "已下载的安装包：$installer"
    Write-Output '详细步骤见 docs\run-guide.md 第 4 节。'
    exit 1
}

& docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Output 'Docker 引擎未运行，请先启动 Docker Desktop，等待状态变为 Engine running 后重试。'
    exit 1
}

if (-not (Test-Path (Join-Path $root '.env'))) {
    Copy-Item (Join-Path $root '.env.example') (Join-Path $root '.env')
    Write-Output '已从 .env.example 生成 .env'
}

Write-Output '开始构建镜像并启动服务（首次构建需要下载基础镜像与依赖，耗时取决于网络）...'
& docker compose up -d --build
if ($LASTEXITCODE -ne 0) {
    Write-Output 'docker compose 启动失败，请根据上方输出排查（常见原因：拉取镜像超时，可在 Docker Desktop 配置 registry-mirrors）。'
    exit 1
}

Write-Output ''
& docker compose ps
Write-Output ''
Write-Output '部署完成：'
Write-Output '  访问地址  http://localhost'
Write-Output '  健康检查  http://localhost/actuator/health'
Write-Output '  演示账号  admin / teacher1 / student1，密码 123456'
Write-Output '  查看日志  docker compose logs -f backend'
