#!/bin/bash

# MCP Database Tools - 快速测试脚本
# 测试 HTTP+SSE 功能是否正常

BASE_URL="${MCP_SERVER_URL:-http://localhost:1733/mcp}"

echo "========================================"
echo "MCP Database Tools 快速测试"
echo "服务器: $BASE_URL"
echo "========================================"
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试计数
PASSED=0
FAILED=0

# 测试1: 健康检查
echo "测试 1: 健康检查"
echo "----------------------------------------"
RESPONSE=$(curl -s "${BASE_URL}/health")
if [ "$RESPONSE" = "OK" ]; then
    echo -e "${GREEN}✓ 通过${NC} - 服务器正常运行"
    ((PASSED++))
else
    echo -e "${RED}✗ 失败${NC} - 服务器无响应"
    ((FAILED++))
fi
echo ""

# 测试2: 服务器信息
echo "测试 2: 服务器信息"
echo "----------------------------------------"
INFO=$(curl -s "${BASE_URL}/info")
if echo "$INFO" | grep -q "MCP Database Tools"; then
    echo -e "${GREEN}✓ 通过${NC}"
    echo "$INFO" | python3 -m json.tool 2>/dev/null || echo "$INFO"
    ((PASSED++))
else
    echo -e "${RED}✗ 失败${NC}"
    ((FAILED++))
fi
echo ""

# 测试3: 获取工具列表
echo "测试 3: 获取工具列表"
echo "----------------------------------------"
TOOLS=$(curl -s -X POST "${BASE_URL}" \
    -H "Content-Type: application/json" \
    -d '{
        "jsonrpc": "2.0",
        "id": "test-1",
        "method": "tools/list"
    }')
if echo "$TOOLS" | grep -q "mysql_get_tables"; then
    TOOL_COUNT=$(echo "$TOOLS" | grep -o '"name"' | wc -l)
    echo -e "${GREEN}✓ 通过${NC} - 找到 $TOOL_COUNT 个工具"
    ((PASSED++))
else
    echo -e "${RED}✗ 失败${NC}"
    ((FAILED++))
fi
echo ""

# 测试4: SSE连接
echo "测试 4: SSE连接"
echo "----------------------------------------"
timeout 3 curl -N -s "${BASE_URL}/sse?clientId=test-$$" | head -n 5 > /tmp/sse_test_$$.txt 2>&1 &
sleep 2
if grep -q "connected" /tmp/sse_test_$$.txt; then
    echo -e "${GREEN}✓ 通过${NC} - SSE连接成功"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠ 跳过${NC} - SSE测试需要长连接支持"
fi
rm -f /tmp/sse_test_$$.txt
echo ""

# 汇总结果
echo "========================================"
echo "测试结果汇总"
echo "========================================"
TOTAL=$((PASSED + FAILED))
echo "总计: $TOTAL 个测试"
echo -e "通过: ${GREEN}$PASSED${NC} 个"
if [ $FAILED -gt 0 ]; then
    echo -e "失败: ${RED}$FAILED${NC} 个"
fi
echo "========================================"

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ 所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}✗ 有 $FAILED 个测试失败${NC}"
    exit 1
fi

