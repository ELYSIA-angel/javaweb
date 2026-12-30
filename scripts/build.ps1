﻿# 构建后端 jar 与前端静态资源
# 用法：powershell -ExecutionPolicy Bypass -File scripts\build.ps1

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot

Write-Output '构建后端 ...'
Push-Location (Join-Path $root 'backend')
& .\mvnw.cmd -q -B -DskipTests package
if ($LASTEXITCODE -ne 0) { throw '后端构建失败' }
Pop-Location
Write-Output '后端构建完成：backend\target\campuswork-backend-0.1.0.jar'

Write-Output '构建前端 ...'
Push-Location (Join-Path $root 'frontend')
if (-not (Test-Path 'node_modules')) { npm install --no-fund --no-audit }
npm run build
if ($LASTEXITCODE -ne 0) { throw '前端构建失败' }
Pop-Location
Write-Output '前端构建完成：frontend\dist'
