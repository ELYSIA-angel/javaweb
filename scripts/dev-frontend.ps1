﻿# 启动前端开发服务器（Vite，带 /api 代理到 http://localhost:8080）
# 用法：powershell -ExecutionPolicy Bypass -File scripts\dev-frontend.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$frontend = Join-Path $root 'frontend'
Set-Location $frontend

if (-not (Test-Path (Join-Path $frontend 'node_modules'))) {
    Write-Output '首次运行，正在安装前端依赖 ...'
    npm install --no-fund --no-audit
}

Write-Output '前端启动中：http://localhost:5173（Ctrl+C 停止）'
npm run dev
