﻿# 本地开发环境初始化（一次性）
# 作用：下载便携版 PostgreSQL 并初始化数据目录到 $env:USERPROFILE\.local\share\campuswork
# 使用方法：powershell -ExecutionPolicy Bypass -File scripts\env-setup.ps1

$ErrorActionPreference = 'Stop'

$root = Join-Path $env:USERPROFILE '.local\share\campuswork'
$jarUrl = 'https://repo1.maven.org/maven2/io/zonky/test/postgres/embedded-postgres-binaries-windows-amd64/19.0.0/embedded-postgres-binaries-windows-amd64-19.0.0.jar'
$jar = Join-Path $root 'pg-bin.jar'
$jdir = Join-Path $root 'pg-jar'
$pg = Join-Path $root 'pg'
$data = Join-Path $root 'pgdata'

New-Item -ItemType Directory -Force -Path $root | Out-Null

if (-not (Test-Path $jar)) {
    Write-Output "下载 PostgreSQL 便携二进制 ..."
    curl.exe -sSL --fail --retry 3 -o $jar $jarUrl
}

if (-not (Test-Path (Join-Path $pg 'bin\postgres.exe'))) {
    New-Item -ItemType Directory -Force -Path $jdir | Out-Null
    tar -xf $jar -C $jdir
    New-Item -ItemType Directory -Force -Path $pg | Out-Null
    tar -xf (Join-Path $jdir 'postgres-windows-x86_64.txz') -C $pg
}

if (-not (Test-Path (Join-Path $data 'PG_VERSION'))) {
    Write-Output "初始化数据目录 ..."
    & (Join-Path $pg 'bin\initdb.exe') -D $data -U campuswork -A trust -E UTF8 --locale=C | Out-Null
}

Write-Output "PostgreSQL 就绪：$pg"
Write-Output "数据目录：$data"
Write-Output "下一步：powershell -ExecutionPolicy Bypass -File scripts\dev-db.ps1 start"
