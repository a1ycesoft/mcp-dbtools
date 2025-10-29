@echo off
REM MCP Database Tools - 快速测试脚本 (Windows)
REM 测试 HTTP+SSE 功能是否正常

setlocal enabledelayedexpansion

if "%MCP_SERVER_URL%"=="" (
    set BASE_URL=http://localhost:1733/mcp
) else (
    set BASE_URL=%MCP_SERVER_URL%
)

echo ========================================
echo MCP Database Tools 快速测试
echo 服务器: %BASE_URL%
echo ========================================
echo.

set PASSED=0
set FAILED=0

REM 测试1: 健康检查
echo 测试 1: 健康检查
echo ----------------------------------------
curl -s "%BASE_URL%/health" > temp_response.txt
set /p RESPONSE=<temp_response.txt
if "%RESPONSE%"=="OK" (
    echo [92m√ 通过[0m - 服务器正常运行
    set /a PASSED+=1
) else (
    echo [91m× 失败[0m - 服务器无响应
    set /a FAILED+=1
)
del temp_response.txt
echo.

REM 测试2: 服务器信息
echo 测试 2: 服务器信息
echo ----------------------------------------
curl -s "%BASE_URL%/info" > temp_info.txt
findstr /C:"MCP Database Tools" temp_info.txt >nul
if %errorlevel%==0 (
    echo [92m√ 通过[0m
    type temp_info.txt
    set /a PASSED+=1
) else (
    echo [91m× 失败[0m
    set /a FAILED+=1
)
del temp_info.txt
echo.

REM 测试3: 获取工具列表
echo 测试 3: 获取工具列表
echo ----------------------------------------
curl -s -X POST "%BASE_URL%" ^
    -H "Content-Type: application/json" ^
    -d "{\"jsonrpc\":\"2.0\",\"id\":\"test-1\",\"method\":\"tools/list\"}" > temp_tools.txt
findstr /C:"mysql_get_tables" temp_tools.txt >nul
if %errorlevel%==0 (
    echo [92m√ 通过[0m - 工具列表正常
    set /a PASSED+=1
) else (
    echo [91m× 失败[0m
    set /a FAILED+=1
)
del temp_tools.txt
echo.

REM 汇总结果
echo ========================================
echo 测试结果汇总
echo ========================================
set /a TOTAL=PASSED+FAILED
echo 总计: %TOTAL% 个测试
echo 通过: %PASSED% 个
if %FAILED% GTR 0 (
    echo 失败: %FAILED% 个
)
echo ========================================

if %FAILED%==0 (
    echo [92m√ 所有测试通过！[0m
    exit /b 0
) else (
    echo [91m× 有 %FAILED% 个测试失败[0m
    exit /b 1
)

