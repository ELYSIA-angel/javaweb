# 停止并移除 Docker 部署容器（保留数据库与上传文件数据卷）
# 如需同时清空数据卷，请手工执行：docker compose down -v
# 用法：powershell -ExecutionPolicy Bypass -File scripts\docker-stop.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

& docker compose down
Write-Output '已停止容器，数据卷 pgdata / uploads 仍保留。'
