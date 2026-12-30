# Run against a local SkillBridge instance and its matching MySQL database.
# Creates synthetic records and removes only records identified by this run's UUID.
param(
    [string]$Api = 'http://localhost:18080/api',
    [string]$Database = 'skill_bridge_db'
)
$ErrorActionPreference = 'Stop'
if (-not $env:DB_PASSWORD -or -not $env:DB_USER) { throw 'Set DB_USER and DB_PASSWORD for test cleanup.' }
if ($Database -notmatch '^[A-Za-z0-9_]+$') { throw 'Invalid database name.' }
$run = 'smoke-' + [guid]::NewGuid().ToString('N')
$skill = $run
$password = 'Synthetic-test-password-42'
$headers = @{}
function Invoke-SkillBridgeRequest($Method, $Path, $Token, $Body) {
    $h = @{}
    if ($Token) { $h.Authorization = "Bearer $Token" }
    $argsMap = @{ Uri = "$Api$Path"; Method = $Method; Headers = $h; ContentType = 'application/json'; ErrorAction = 'Stop' }
    if ($null -ne $Body) { $argsMap.Body = ($Body | ConvertTo-Json -Depth 8 -Compress) }
    $response = Invoke-RestMethod @argsMap
    foreach ($item in $response) { Write-Output $item }
}
function Assert-StatusDenied($Method, $Path, $Token, $Body, $Expected) {
    try { $null = Invoke-SkillBridgeRequest $Method $Path $Token $Body }
    catch {
        $status = [int]$_.Exception.Response.StatusCode
        if ($status -eq $Expected) { return }
        throw
    }
    throw "Expected HTTP $Expected for $Path"
}
function New-TestAccount($Suffix, $Role) {
    Invoke-SkillBridgeRequest POST '/auth/signup' $null @{
        name = "Synthetic $Suffix"; email = "$run-$Suffix@example.invalid"; password = $password; role = $Role
    }
}
try {
    $youth = New-TestAccount 'youth' 'YOUTH'
    $other = New-TestAccount 'other' 'YOUTH'
    $employer = New-TestAccount 'employer' 'EMPLOYER'
    $stranger = New-TestAccount 'stranger' 'EMPLOYER'
    $null = Invoke-SkillBridgeRequest PUT '/platform/profile' $youth.token @{
        fullName = 'Synthetic Test Person'; age = 22; education = 'Test degree'; location = 'Test location'
        skills = @($skill); preferredJobRole = 'Test Developer'
    }
    $otherProfile = Invoke-SkillBridgeRequest GET '/platform/profile' $other.token $null
    if ($otherProfile.fullName -eq 'Synthetic Test Person') { throw 'Profile privacy failure' }
    Assert-StatusDenied GET '/youth' $youth.token $null 403
    Assert-StatusDenied GET '/platform/profile' $employer.token $null 403
    $job = Invoke-SkillBridgeRequest POST '/platform/jobs' $employer.token @{
        title = "$run Test Developer"; company = 'Synthetic Test Company'; location = 'Test location'
        description = 'Temporary smoke test'; skills = @($skill)
    }
    $updated = Invoke-SkillBridgeRequest PUT '/platform/profile' $youth.token @{
        fullName = 'Updated Synthetic Person'; age = 23; education = 'Updated degree'; location = 'Test location'
        skills = @($skill); preferredJobRole = 'Test Developer'
    }
    if ($updated.fullName -ne 'Updated Synthetic Person') { throw 'Profile update failed' }
    $gap = Invoke-SkillBridgeRequest GET "/platform/skill-gap/$($job.id)" $youth.token $null
    if ($gap.matchPercentage -ne 100) { throw 'Skill gap analysis failed' }
    Assert-StatusDenied GET "/platform/skill-gap/$($job.id)" $employer.token $null 403
    $matches = @(Invoke-SkillBridgeRequest GET '/platform/recommendations' $youth.token $null)
    if (-not ($matches | Where-Object { $_.id -eq $job.id -and $_.matchPercentage -eq 100 })) { throw 'Recommendation mismatch' }
    $application = Invoke-SkillBridgeRequest POST "/platform/applications/$($job.id)" $youth.token $null
    Assert-StatusDenied POST "/platform/applications/$($job.id)" $youth.token $null 409
    $own = @(Invoke-SkillBridgeRequest GET '/platform/applications' $employer.token $null)
    $foreign = @(Invoke-SkillBridgeRequest GET '/platform/applications' $stranger.token $null | Where-Object { $null -ne $_ })
    if (-not ($own | Where-Object { $_.id -eq $application.id })) { throw 'Applicant missing' }
    if ($foreign.Count -ne 0) { throw 'Employer privacy failure' }
    Assert-StatusDenied PUT "/platform/applications/$($application.id)" $stranger.token @{ status = 'SHORTLISTED' } 403
    $null = Invoke-SkillBridgeRequest PUT "/platform/applications/$($application.id)" $employer.token @{ status = 'SHORTLISTED' }
    $null = Invoke-SkillBridgeRequest PUT '/platform/resume' $youth.token @{ summary = 'Test summary'; experience = ''; projects = '' }
    $resume = Invoke-SkillBridgeRequest GET '/platform/resume' $youth.token $null
    if ($resume.summary -ne 'Test summary') { throw 'Resume save failure' }
    $score = Invoke-SkillBridgeRequest POST '/platform/assessments' $youth.token @{ skill = 'Programming'; answers = @(0,1,0) }
    if ($score.score -ne 3) { throw 'Assessment grading failure' }
    $notices = @(Invoke-SkillBridgeRequest GET '/platform/notices' $youth.token $null)
    if (-not ($notices | Where-Object { $_.message -match 'SHORTLISTED' })) { throw 'Notice missing' }
    $null = Invoke-SkillBridgeRequest POST '/auth/login' $null @{ email = "$run-youth@example.invalid"; password = $password }
    $null = Invoke-SkillBridgeRequest DELETE '/platform/profile' $youth.token $null
    $withdrawn = @(Invoke-SkillBridgeRequest GET '/platform/applications' $youth.token $null)
    if (-not ($withdrawn | Where-Object { $_.status -eq 'WITHDRAWN' })) { throw 'Profile deletion did not withdraw applications' }
    $null = Invoke-SkillBridgeRequest POST '/auth/logout' $youth.token $null
    Assert-StatusDenied GET '/platform/profile' $youth.token $null 401
    Write-Output 'PASS: login, privacy, profile, recommendations, applications, employer review, resume, assessments and notices.'
}
finally {
    # The generated UUID scopes every deletion to this test run.
    $sql = @"
START TRANSACTION;
SET @run = '$run';
CREATE TEMPORARY TABLE smoke_accounts AS SELECT id, profile_id FROM accounts WHERE email IN (CONCAT(@run,'-youth@example.invalid'),CONCAT(@run,'-other@example.invalid'),CONCAT(@run,'-employer@example.invalid'),CONCAT(@run,'-stranger@example.invalid'));
CREATE TEMPORARY TABLE smoke_jobs AS SELECT id FROM jobs WHERE owner_account_id IN (SELECT id FROM smoke_accounts);
DELETE FROM activity_notices WHERE account_id IN (SELECT id FROM smoke_accounts);
DELETE FROM assessment_results WHERE account_id IN (SELECT id FROM smoke_accounts);
DELETE FROM resume_drafts WHERE account_id IN (SELECT id FROM smoke_accounts);
DELETE FROM login_sessions WHERE account_id IN (SELECT id FROM smoke_accounts);
DELETE FROM job_applications WHERE account_id IN (SELECT id FROM smoke_accounts) OR job_id IN (SELECT id FROM smoke_jobs);
DELETE FROM job_required_skills WHERE job_id IN (SELECT id FROM smoke_jobs);
DELETE FROM youth_skills WHERE youth_id IN (SELECT profile_id FROM smoke_accounts WHERE profile_id IS NOT NULL);
DELETE FROM jobs WHERE id IN (SELECT id FROM smoke_jobs);
DELETE FROM youth_profiles WHERE id IN (SELECT profile_id FROM smoke_accounts WHERE profile_id IS NOT NULL);
DELETE FROM accounts WHERE id IN (SELECT id FROM smoke_accounts);
DELETE FROM skills WHERE name = @run AND NOT EXISTS (SELECT 1 FROM youth_skills ys WHERE ys.skill_id = skills.id) AND NOT EXISTS (SELECT 1 FROM job_required_skills js WHERE js.skill_id = skills.id);
COMMIT;
"@
    $previous = $env:MYSQL_PWD
    $env:MYSQL_PWD = $env:DB_PASSWORD
    try {
        $sql | mysql.exe --host=127.0.0.1 --user=$env:DB_USER --database=$Database
        if ($LASTEXITCODE -ne 0) { throw "Cleanup failed for test run $run" }
        Write-Output 'Synthetic test records cleaned up.'
    } finally { $env:MYSQL_PWD = $previous }
}
