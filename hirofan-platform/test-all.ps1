$ErrorActionPreference = "Continue"

Write-Host "==============================================" -ForegroundColor Yellow
Write-Host "  HiroFan Platform - End-to-End Test" -ForegroundColor Yellow
Write-Host "==============================================" -ForegroundColor Yellow

function Test-Get($name, $url, $expectStatus = 200) {
    Write-Host "`n>>> $name : $url" -ForegroundColor Cyan
    try {
        $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        Write-Host "    OK [$($r.StatusCode)]" -ForegroundColor Green
        return $r
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        Write-Host "    FAIL status=$code msg=$($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

function Test-Post($name, $url, $body, $headers = @{}) {
    Write-Host "`n>>> $name : POST $url" -ForegroundColor Cyan
    try {
        $r = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $body -Headers $headers
        Write-Host "    OK code=$($r.code) msg=$($r.message)" -ForegroundColor Green
        return $r
    } catch {
        Write-Host "    FAIL $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

# 1. Health checks
Write-Host "`n========== 1. Health Checks ==========" -ForegroundColor Magenta
Test-Get "auth-service"    "http://localhost:8081/auth/health"
Test-Get "user-service"    "http://localhost:8082/profile/health"
Test-Get "video-service"   "http://localhost:8083/videos/health"
Test-Get "stream-service"  "http://localhost:8084/health"
Test-Get "gateway -> auth"  "http://localhost:8080/api/auth/health"

# 2. Register + Login
Write-Host "`n========== 2. Register and Login ==========" -ForegroundColor Magenta
$ts = Get-Date -Format "HHmmss"
$user = "hirofan$ts"
$pwd = "123456"

$reg = Test-Post "Register" "http://localhost:8081/auth/register" "{""username"":""$user"",""password"":""$pwd"",""nickname"":""HiroFan""}"
$login = Test-Post "Login" "http://localhost:8081/auth/login" "{""username"":""$user"",""password"":""$pwd""}"

$token = $null
if ($login -and $login.data -and $login.data.token) {
    $token = $login.data.token
    Write-Host "    TOKEN=$($token.Substring(0,30))..." -ForegroundColor DarkGray
} else {
    Write-Host "    No token received, stopping here." -ForegroundColor Red
    exit 1
}

# 3. Gateway + JWT auth
Write-Host "`n========== 3. Gateway JWT Auth ==========" -ForegroundColor Magenta

Write-Host "`n>>> Without token -> expect 401" -ForegroundColor Cyan
try {
    $r = Invoke-WebRequest -Uri "http://localhost:8080/api/user/profile/me" -UseBasicParsing -TimeoutSec 5
    Write-Host "    UNEXPECTED SUCCESS (should be 401)" -ForegroundColor Yellow
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    if ($code -eq 401) {
        Write-Host "    OK got 401 Unauthorized" -ForegroundColor Green
    } else {
        Write-Host "    FAIL got $code" -ForegroundColor Red
    }
}

$h = @{ Authorization = "Bearer $token" }
Write-Host "`n>>> With token -> /api/user/profile/me" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8080/api/user/profile/me" -Headers $h
    Write-Host "    OK code=$($r.code)" -ForegroundColor Green
} catch {
    Write-Host "    FAIL $($_.Exception.Message)" -ForegroundColor Red
}

# 4. Video list
Write-Host "`n========== 4. Video List ==========" -ForegroundColor Magenta
try {
    $r = Invoke-RestMethod -Uri "http://localhost:8080/api/video/videos" -Headers $h
    Write-Host "    OK code=$($r.code)" -ForegroundColor Green
} catch {
    Write-Host "    FAIL $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n==============================================" -ForegroundColor Yellow
Write-Host "  Done!" -ForegroundColor Yellow
Write-Host "==============================================" -ForegroundColor Yellow
Write-Host "`nNacos    : http://192.168.100.128:8848/nacos  (nacos/nacos)"
Write-Host "Knife4j  : http://localhost:8081/doc.html"
Write-Host "MinIO    : http://192.168.100.128:9001"