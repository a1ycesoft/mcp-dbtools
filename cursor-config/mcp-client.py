#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
MCP Database Tools Server - Cursor客户端适配器 (Python版本)

这个脚本将HTTP MCP服务器适配为Cursor期望的stdio接口
使用MCP SDK实现标准的MCP协议通信
"""

import asyncio
import json
import os
import sys
from typing import Any
import httpx
from mcp.server import Server
from mcp.types import Tool, TextContent
import mcp.server.stdio

# MCP服务器URL（可通过环境变量配置）
MCP_SERVER_URL = os.environ.get('MCP_SERVER_URL', 'http://localhost:8080/mcp')

# 创建服务器实例
app = Server("dbtools-client")

async def check_server_health() -> bool:
    """
    检查HTTP服务器是否健康
    """
    try:
        health_url = MCP_SERVER_URL.replace('/mcp', '/mcp/health')
        async with httpx.AsyncClient() as client:
            response = await client.get(health_url, timeout=5.0)
            return response.status_code == 200 and response.text.strip() == 'OK'
    except Exception:
        return False

async def forward_to_http_server(method: str, params: dict = None) -> dict:
    """
    将请求转发到HTTP服务器
    
    Args:
        method: MCP方法名
        params: 方法参数
        
    Returns:
        服务器响应
    """
    try:
        request_data = {
            "jsonrpc": "2.0",
            "id": 1,
            "method": method,
            "params": params or {}
        }
        
        async with httpx.AsyncClient() as client:
            response = await client.post(
                MCP_SERVER_URL,
                json=request_data,
                headers={'Content-Type': 'application/json'},
                timeout=30.0
            )
            response.raise_for_status()
            return response.json()
            
    except httpx.HTTPError as e:
        return {
            "error": {
                "code": -32603,
                "message": f"HTTP请求失败: {str(e)}"
            }
        }
    except Exception as e:
        return {
            "error": {
                "code": -32603,
                "message": f"请求失败: {str(e)}"
            }
        }

@app.list_tools()
async def list_tools() -> list[Tool]:
    """
    从HTTP服务器获取可用的工具列表
    """
    try:
        response = await forward_to_http_server("tools/list")
        
        if "error" in response:
            # 返回空列表，但记录错误
            print(f"获取工具列表失败: {response['error']['message']}", file=sys.stderr)
            return []
        
        result = response.get("result", {})
        tools_data = result.get("tools", [])
        
        # 转换为MCP Tool对象
        tools = []
        for tool_data in tools_data:
            tools.append(Tool(
                name=tool_data.get("name", ""),
                description=tool_data.get("description", ""),
                inputSchema=tool_data.get("inputSchema", {})
            ))
        
        return tools
        
    except Exception as e:
        print(f"列出工具时出错: {e}", file=sys.stderr)
        return []

@app.call_tool()
async def call_tool(name: str, arguments: Any) -> list[TextContent]:
    """
    调用HTTP服务器上的工具
    
    Args:
        name: 工具名称
        arguments: 工具参数
        
    Returns:
        工具执行结果
    """
    try:
        response = await forward_to_http_server("tools/call", {
            "name": name,
            "arguments": arguments
        })
        
        if "error" in response:
            error_msg = response["error"].get("message", "未知错误")
            return [TextContent(
                type="text",
                text=f"❌ 执行失败: {error_msg}"
            )]
        
        result = response.get("result", {})
        
        # 处理返回结果
        content = result.get("content", [])
        
        # 转换为TextContent列表
        text_contents = []
        for item in content:
            if isinstance(item, dict) and item.get("type") == "text":
                text_contents.append(TextContent(
                    type="text",
                    text=item.get("text", "")
                ))
            elif isinstance(item, str):
                text_contents.append(TextContent(
                    type="text",
                    text=item
                ))
        
        # 如果没有内容，返回原始JSON
        if not text_contents:
            text_contents.append(TextContent(
                type="text",
                text=json.dumps(result, ensure_ascii=False, indent=2)
            ))
        
        return text_contents
        
    except Exception as e:
        return [TextContent(
            type="text",
            text=f"❌ 调用工具时出错: {str(e)}"
        )]

async def main():
    """
    主函数：启动MCP服务器
    """
    # 首先检查HTTP服务器是否运行
    if not await check_server_health():
        print(f'Error: MCP Database Tools Server is not running at {MCP_SERVER_URL}', file=sys.stderr)
        print('Please start the server first:', file=sys.stderr)
        print('  cd D:/projects/mcp-dbtools', file=sys.stderr)
        print('  start.bat (Windows) or ./start.sh (Linux/Mac)', file=sys.stderr)
        sys.exit(1)
    
    # 使用stdio传输协议运行服务器
    async with mcp.server.stdio.stdio_server() as (read_stream, write_stream):
        await app.run(
            read_stream,
            write_stream,
            app.create_initialization_options()
        )

if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        pass
    except Exception as e:
        print(f"Fatal error: {e}", file=sys.stderr)
        sys.exit(1)
