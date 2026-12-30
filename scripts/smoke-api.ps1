﻿# 后端接口冒烟测试（需先启动本地 PostgreSQL 与后端）
# 用法：powershell -ExecutionPolicy Bypass -File scripts\smoke-api.ps1
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$base = 'http://127.0.0.1:8080'

function Invoke-Api($method, $path, $session, $body) {
    $params = @{ Uri = "$base$path"; Method = $method; UseBasicParsing = $true; TimeoutSec = 20 }
    if ($session) { $params.WebSession = $session }
    if ($body) {
        $json = $body | ConvertTo-Json -Depth 10 -Compress
        $params.ContentType = 'application/json; charset=utf-8'
        $params.Body = [System.Text.Encoding]::UTF8.GetBytes($json)
    }
    try {
        $resp = Invoke-WebRequest @params
        $text = [System.Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray())
        return @{ ok = $true; status = [int]$resp.StatusCode; json = ($text | ConvertFrom-Json) }
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $stream = $resp.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::UTF8)
            $text = $reader.ReadToEnd()
            $status = [int]$resp.StatusCode
            $parsed = $null
            try { $parsed = $text | ConvertFrom-Json } catch { }
            return @{ ok = $false; status = $status; json = $parsed; raw = $text }
        }
        throw
    }
}

function Login($username, $password = '123456') {
    $s = $null
    $r = Invoke-Api 'POST' '/api/auth/login' $null @{ username = $username; password = $password }
    if (-not $r.ok) { throw "登录失败 $username => $($r.status) $($r.raw)" }
    # Invoke-Api 每次新建 WebSession 不保留 cookie，这里单独用 Invoke-WebRequest 处理会话
    $p = @{ Uri = "$base/api/auth/login"; Method = 'Post'; ContentType = 'application/json'; Body = ('{"username":"' + $username + '","password":"' + $password + '"}'); UseBasicParsing = $true }
    $null = Invoke-WebRequest @p -SessionVariable s
    return $s
}

function Check($name, $cond, $detail = '') {
    if ($cond) { Write-Output "[PASS] $name" }
    else { Write-Output "[FAIL] $name $detail"; exit 1 }
}

# 等待后端就绪
$up = $false
for ($i = 0; $i -lt 30; $i++) {
    try {
        $h = Invoke-Api 'GET' '/actuator/health' $null
        if ($h.ok) { $up = $true; break }
    } catch { }
    Start-Sleep -Seconds 2
}
Check '后端健康检查' $up
Start-Sleep -Seconds 3

$teacher = Login 'teacher1'
$student = Login 'student1'

# 1. 题库
$q1 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'SINGLE_CHOICE'; title = '冒烟-单选题'; difficulty = 'EASY'; knowledgePoint = '冒烟测试'; defaultScore = 10; options = @(@{key='A';text='选项A'}, @{key='B';text='选项B'}); standardAnswer = 'A' }
Check '创建单选题' $q1.ok -and $q1.json.code -eq 0 $q1.raw
$q2 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'MULTIPLE_CHOICE'; title = '冒烟-多选题'; difficulty = 'MEDIUM'; knowledgePoint = '冒烟测试'; defaultScore = 10; options = @(@{key='A';text='甲'}, @{key='B';text='乙'}, @{key='C';text='丙'}); standardAnswer = 'A,C' }
Check '创建多选题' $q2.ok
$q3 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'TRUE_FALSE'; title = '冒烟-判断题'; difficulty = 'EASY'; knowledgePoint = '冒烟测试'; defaultScore = 5; standardAnswer = 'true' }
Check '创建判断题' $q3.ok
$q4 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'FILL_BLANK'; title = '冒烟-填空题'; difficulty = 'MEDIUM'; knowledgePoint = '冒烟测试'; defaultScore = 5; standardAnswer = 'TCP|传输控制协议' }
Check '创建填空题' $q4.ok
$q5 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'SHORT_ANSWER'; title = '冒烟-简答题'; difficulty = 'HARD'; knowledgePoint = '冒烟测试'; defaultScore = 10; standardAnswer = '参考答案' }
Check '创建简答题' $q5.ok
$q6 = Invoke-Api 'POST' '/api/questions' $teacher @{ type = 'PROGRAMMING'; title = '冒烟-编程题'; difficulty = 'MEDIUM'; knowledgePoint = '冒烟测试'; defaultScore = 10; programmingLanguage = 'java'; standardAnswer = '' }
Check '创建编程题' $q6.ok

$sc = Invoke-Api 'POST' '/api/questions' $student @{ type = 'TRUE_FALSE'; title = '学生越权题'; standardAnswer = 'true' }
Check '学生不能建题（RBAC）' ($sc.status -eq 400) "$($sc.status) $($sc.raw)"

$qid1 = $q1.json.data.id; $qid2 = $q2.json.data.id; $qid3 = $q3.json.data.id
$qid4 = $q4.json.data.id; $qid5 = $q5.json.data.id; $qid6 = $q6.json.data.id

$list = Invoke-Api 'GET' '/api/questions?keyword=冒烟' $teacher
Check '题库检索' ($list.ok -and $list.json.data.total -ge 6)

# 2. 创建并发布试卷（手动组卷）
$now = Get-Date
$req = @{
    title = '冒烟-综合测验'
    type = 'EXAM'
    teachingClassId = 1
    startTime = $now.AddMinutes(-5).ToString('o')
    endTime = $now.AddHours(2).ToString('o')
    durationMinutes = 120
    totalScore = 50
    description = '接口冒烟测试试卷'
    assembly = 'MANUAL'
    questions = @(
        @{ questionId = $qid1; score = 10 },
        @{ questionId = $qid2; score = 10 },
        @{ questionId = $qid3; score = 5 },
        @{ questionId = $qid4; score = 5 },
        @{ questionId = $qid5; score = 10 },
        @{ questionId = $qid6; score = 10 }
    )
}
$create = Invoke-Api 'POST' '/api/assessments' $teacher $req
Check '创建试卷（草稿）' ($create.ok -and $create.json.data.assessment.status -eq 'DRAFT') $create.raw
$aid = $create.json.data.assessment.id

$pub = Invoke-Api 'POST' "/api/assessments/$aid/publish" $teacher
Check '发布试卷（自动进入进行中）' ($pub.ok -and $pub.json.data.assessment.status -eq 'RUNNING') $pub.raw

# 3. 学生作答
$paper = Invoke-Api 'GET' "/api/assessments/$aid/paper" $student
Check '学生获取试卷' ($paper.ok -and $paper.json.data.questions.Count -eq 6) $paper.raw
$subId = $paper.json.data.submissionId
$ver = $paper.json.data.version

$answers = @(
    @{ qid = $qid1; text = 'A' },
    @{ qid = $qid2; text = 'A,C' },
    @{ qid = $qid3; text = 'true' },
    @{ qid = $qid4; text = 'TCP' },
    @{ qid = $qid5; text = '简答：进程是资源分配单位，线程是调度单位。' },
    @{ qid = $qid6; text = 'public class Main { public static void main(String[] args){ System.out.println("hello"); } }' }
)
foreach ($a in $answers) {
    $sa = Invoke-Api 'POST' "/api/submissions/$subId/autosave" $student @{ questionId = $a.qid; answer = $a.text; expectedVersion = $ver }
    Check "自动保存题目 $($a.qid)" ($sa.ok -and $sa.json.code -eq 0) $sa.raw
    if ($sa.ok) { $ver = $sa.json.data.version }
}

# 版本冲突
$conflict = Invoke-Api 'POST' "/api/submissions/$subId/autosave" $student @{ questionId = $qid1; answer = 'B'; expectedVersion = ($ver - 5) }
Check '自动保存乐观锁冲突拦截' (-not $conflict.ok) "status=$($conflict.status)"

# 交卷（幂等）
$submit = Invoke-Api 'POST' "/api/submissions/$subId/submit" $student @{ requestId = 'req-smoke-1' }
Check '交卷成功' ($submit.ok -and $submit.json.data.status -eq 'SUBMITTED') $submit.raw
$firstId = $submit.json.data.submissionId
$submitAgain = Invoke-Api 'POST' "/api/submissions/$subId/submit" $student @{ requestId = 'req-smoke-2' }
Check '重复交卷幂等' ($submitAgain.ok -and $submitAgain.json.data.alreadySubmitted -eq $true) $submitAgain.raw

$close = Invoke-Api 'POST' "/api/assessments/$aid/close" $teacher
Check '教师收卷（进行中→已截止）' ($close.ok -and $close.json.data.assessment.status -eq 'CLOSED') $close.raw

# 等待判题 Worker
Start-Sleep -Seconds 5
$detailAfterJudge = Invoke-Api 'GET' "/api/submissions/$subId" $teacher
Check '教师查看判分明细' ($detailAfterJudge.ok) $detailAfterJudge.raw
$judgeAnswer = $detailAfterJudge.json.data.answers | Where-Object { $_.questionId -eq $qid6 }
Check '编程题异步判题通过' ($judgeAnswer.graded -eq $true -and $judgeAnswer.score -eq 10) ($judgeAnswer | ConvertTo-Json -Compress)
$shortAnswer = $detailAfterJudge.json.data.answers | Where-Object { $_.questionId -eq $qid5 }
Check '简答题待人工批改' ($shortAnswer.graded -eq $false) ($shortAnswer | ConvertTo-Json -Compress)

# 4. 教师人工批改简答题
$grade = Invoke-Api 'POST' "/api/submissions/$subId/grade" $teacher @{ items = @(@{ questionId = $qid5; score = 8; feedback = '要点基本完整' }) }
Check '人工批改简答题' ($grade.ok) $grade.raw
Check '人工批改后总分为 48' ($grade.json.data.totalScore -eq 48) ($grade.json.data.totalScore)

# 5. 发布成绩
$pg = Invoke-Api 'POST' "/api/assessments/$aid/publish-grades" $teacher
Check '发布成绩' ($pg.ok -and $pg.json.data.assessment.status -eq 'GRADED') $pg.raw

$studentDetail = Invoke-Api 'GET' "/api/submissions/$subId" $student
Check '学生查看已发布成绩' ($studentDetail.ok -and $studentDetail.json.data.totalScore -eq 48) $studentDetail.raw

# 6. 申诉与处理
$appeal = Invoke-Api 'POST' "/api/submissions/$subId/appeals" $student @{ reason = '简答题第三点也写了，申请复核' }
Check '学生提交申诉' ($appeal.ok -and $appeal.json.data.status -eq 'PENDING') $appeal.raw
$appealId = $appeal.json.data.id

$handle = Invoke-Api 'POST' "/api/appeals/$appealId/handle" $teacher @{ accept = $true; comment = '复核后补 1 分'; adjustments = @(@{ questionId = $qid5; score = 9; feedback = '复核补分' }) }
Check '教师处理申诉并改分' ($handle.ok -and $handle.json.data.status -eq 'ACCEPTED') $handle.raw
$studentDetail2 = Invoke-Api 'GET' "/api/submissions/$subId" $student
Check '申诉改分后总分 49' ($studentDetail2.ok -and $studentDetail2.json.data.totalScore -eq 49) $studentDetail2.raw

# 7. 通知
$notifications = Invoke-Api 'GET' '/api/notifications' $student
Check '学生收到通知' ($notifications.ok -and $notifications.json.data.Count -ge 3) $notifications.raw

# 8. 归档
$archive = Invoke-Api 'POST' "/api/assessments/$aid/archive" $teacher
Check '归档成绩' ($archive.ok -and $archive.json.data.assessment.status -eq 'ARCHIVED') $archive.raw

Write-Output ''
Write-Output 'ALL SMOKE TESTS PASSED'
