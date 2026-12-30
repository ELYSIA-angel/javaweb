﻿# 本地开发数据库启停脚本
# 用法：powershell -ExecutionPolicy Bypass -File scripts\dev-db.ps1 start|stop|status|reset
# 端口：5432；库：campuswork；用户：campuswork（本地 trust 认证，无需密码）

param(
    [Parameter(Position = 0)]
    [ValidateSet('start', 'stop', 'status', 'reset')]
    [string]$Action = 'start'
)

$ErrorActionPreference = 'Stop'

$root = Join-Path $env:USERPROFILE '.local\share\campuswork'
$pg = Join-Path $root 'pg'
$data = Join-Path $root 'pgdata'
$pgctl = Join-Path $pg 'bin\pg_ctl.exe'
$log = Join-Path $root 'pg.log'
$port = 5432

if (-not (Test-Path $pgctl)) {
    throw "未找到 PostgreSQL，请先运行 scripts\env-setup.ps1"
}

function Invoke-PgCtl {
    param([string[]]$PgArgs)
    $previous = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        & $pgctl @PgArgs *> $null
        $code = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previous
    }
    return $code
}

function Test-PgRunning {
    return ((Invoke-PgCtl @('-D', $data, 'status')) -eq 0)
}

function Test-PgProcess {
    $normalized = ($data -replace '\\', '/').ToLowerInvariant()
    $procs = Get-CimInstance Win32_Process -Filter "Name='postgres.exe'" -ErrorAction SilentlyContinue |
        Where-Object { $_.CommandLine -and ($_.CommandLine -replace '\\', '/').ToLowerInvariant().Contains($normalized) }
    return [bool]$procs
}

function Test-PgPort {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $result = $client.BeginConnect('127.0.0.1', $port, $null, $null)
        return ($result.AsyncWaitHandle.WaitOne(300) -and $client.Connected)
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Start-PgServer {
    # 用 Start-Process 独立启动 pg_ctl，避免 postgres 子进程继承当前 PowerShell 的输出管道导致脚本卡住不返回
    Start-Process -FilePath $pgctl -ArgumentList @(
        '-D', "`"$data`"",
        '-o', "`"-p $port -c listen_addresses=127.0.0.1`"",
        '-l', "`"$log`"",
        'start'
    ) -WindowStyle Hidden
    for ($i = 0; $i -lt 40; $i++) {
        Start-Sleep -Milliseconds 300
        if (Test-PgPort) {
            Write-Output "PostgreSQL 已启动：127.0.0.1:$port（数据目录 $data）"
            return
        }
    }
    throw "PostgreSQL 启动失败，请查看日志 $log"
}

switch ($Action) {
    'start' {
        if ((Test-PgRunning) -or (Test-PgProcess)) {
            Write-Output "PostgreSQL 已在运行：127.0.0.1:$port（数据目录 $data）"
            break
        }
        $pidFile = Join-Path $data 'postmaster.pid'
        if (Test-Path $pidFile) {
            Remove-Item -Force $pidFile
        }
        Start-PgServer
    }
    'stop' {
        if (-not (Test-PgRunning)) {
            Write-Output 'PostgreSQL 未在运行'
            break
        }
        if ((Invoke-PgCtl @('-D', $data, 'stop', '-m', 'fast')) -eq 0) {
            Write-Output 'PostgreSQL 已停止'
        } else {
            throw "PostgreSQL 停止失败，请查看日志 $log"
        }
    }
    'status' {
        if (Test-PgRunning -or (Test-PgProcess)) {
            Write-Output "PostgreSQL 运行中：127.0.0.1:$port（数据目录 $data）"
        } else {
            Write-Output "PostgreSQL 未运行（数据目录 $data）"
        }
    }
    'reset' {
        if (Test-PgRunning) {
            Invoke-PgCtl @('-D', $data, 'stop', '-m', 'immediate') | Out-Null
            Start-Sleep -Seconds 1
        }
        if (Test-Path $data) {
            Remove-Item -Recurse -Force $data
        }
        & (Join-Path $pg 'bin\initdb.exe') -D $data -U campuswork -A trust -E UTF8 --locale=C | Out-Null
        if ($LASTEXITCODE -ne 0) {
            throw 'initdb 执行失败'
        }
        Start-PgServer
        Write-Output 'PostgreSQL 数据目录已重置'
    }
}
