#!/usr/bin/env python3
"""
天气查询 MCP 服务器
提供获取全球城市实时天气信息的工具
"""

import asyncio
import json
from datetime import datetime
from typing import Any
import httpx
from mcp.server import Server
from mcp.types import Tool, TextContent, ImageContent, EmbeddedResource
import mcp.server.stdio

# 创建服务器实例
app = Server("weather-server")

async def get_city_weather(city: str = "Chengdu") -> dict[str, Any]:
    """
    获取指定城市的天气信息
    使用 wttr.in API（免费，无需API key）
    
    Args:
        city: 城市名称（中文或英文），如"北京"、"Beijing"、"上海"、"Shanghai"等
    """
    try:
        async with httpx.AsyncClient() as client:
            # 使用wttr.in API获取天气，JSON格式
            # wttr.in支持中英文城市名
            response = await client.get(
                f"https://wttr.in/{city}?format=j1",
                timeout=10.0
            )
            response.raise_for_status()
            data = response.json()
            
            # 解析天气数据
            current = data.get("current_condition", [{}])[0]
            weather_desc = current.get("weatherDesc", [{}])[0].get("value", "未知")
            
            # 获取中文天气描述
            lang_chinese = current.get("lang_zh", [{}])
            if lang_chinese:
                weather_desc_cn = lang_chinese[0].get("value", weather_desc)
            else:
                weather_desc_cn = weather_desc
            
            temp_c = current.get("temp_C", "N/A")
            feels_like = current.get("FeelsLikeC", "N/A")
            humidity = current.get("humidity", "N/A")
            wind_speed = current.get("windspeedKmph", "N/A")
            wind_dir = current.get("winddir16Point", "N/A")
            pressure = current.get("pressure", "N/A")
            visibility = current.get("visibility", "N/A")
            uv_index = current.get("uvIndex", "N/A")
            
            # 获取今日天气信息
            today = data.get("weather", [{}])[0]
            max_temp = today.get("maxtempC", "N/A")
            min_temp = today.get("mintempC", "N/A")
            sunrise = today.get("astronomy", [{}])[0].get("sunrise", "N/A")
            sunset = today.get("astronomy", [{}])[0].get("sunset", "N/A")
            
            # 从返回数据中获取实际的城市名称
            location_info = data.get("nearest_area", [{}])[0]
            area_name = location_info.get("areaName", [{}])[0].get("value", city)
            country = location_info.get("country", [{}])[0].get("value", "")
            
            # 尝试获取中文地名
            area_name_cn = location_info.get("region", [{}])[0].get("value", area_name)
            
            result = {
                "city": area_name_cn if area_name_cn else area_name,
                "country": country,
                "update_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "current": {
                    "weather": weather_desc_cn,
                    "temperature": f"{temp_c}°C",
                    "feels_like": f"{feels_like}°C",
                    "humidity": f"{humidity}%",
                    "wind": f"{wind_dir} {wind_speed} km/h",
                    "pressure": f"{pressure} mb",
                    "visibility": f"{visibility} km",
                    "uv_index": uv_index
                },
                "today": {
                    "max_temp": f"{max_temp}°C",
                    "min_temp": f"{min_temp}°C",
                    "sunrise": sunrise,
                    "sunset": sunset
                }
            }
            
            return result
            
    except Exception as e:
        return {
            "error": f"获取天气信息失败: {str(e)}",
            "city": city,
            "update_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        }

@app.list_tools()
async def list_tools() -> list[Tool]:
    """
    列出可用的工具
    """
    return [
        Tool(
            name="get_city_weather",
            description="获取指定城市的实时天气信息，包括温度、湿度、风速、气压、能见度、紫外线指数等详细数据。支持全球主要城市，可使用中文或英文城市名。",
            inputSchema={
                "type": "object",
                "properties": {
                    "city": {
                        "type": "string",
                        "description": "城市名称（中文或英文），例如：北京、Beijing、上海、Shanghai、成都、Chengdu、纽约、New York、东京、Tokyo等"
                    }
                },
                "required": ["city"]
            }
        )
    ]

@app.call_tool()
async def call_tool(name: str, arguments: Any) -> list[TextContent]:
    """
    处理工具调用
    """
    if name == "get_city_weather":
        # 获取城市参数
        city = arguments.get("city", "Chengdu")
        
        # 调用天气查询函数
        weather_data = await get_city_weather(city)
        
        # 格式化输出
        if "error" in weather_data and weather_data.get("error"):
            output = f"❌ {weather_data['error']}"
        else:
            # 构建城市信息标题
            city_display = weather_data.get('city', city)
            country_display = weather_data.get('country', '')
            location_title = f"{city_display}"
            if country_display:
                location_title += f", {country_display}"
            
            output = f"""
🌤️ {location_title} 天气信息
📅 更新时间: {weather_data['update_time']}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📊 实时天气
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
🌡️  天气状况: {weather_data['current']['weather']}
🌡️  当前温度: {weather_data['current']['temperature']}
🤔  体感温度: {weather_data['current']['feels_like']}
💧  湿度: {weather_data['current']['humidity']}
💨  风速风向: {weather_data['current']['wind']}
⏲️  气压: {weather_data['current']['pressure']}
👁️  能见度: {weather_data['current']['visibility']}
☀️  紫外线指数: {weather_data['current']['uv_index']}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📅 今日概况
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
🔺  最高温度: {weather_data['today']['max_temp']}
🔻  最低温度: {weather_data['today']['min_temp']}
🌅  日出时间: {weather_data['today']['sunrise']}
🌇  日落时间: {weather_data['today']['sunset']}
"""
        
        return [TextContent(
            type="text",
            text=output
        )]
    else:
        raise ValueError(f"未知的工具: {name}")

async def main():
    """
    主函数：运行MCP服务器
    """
    # 使用stdio传输协议运行服务器
    async with mcp.server.stdio.stdio_server() as (read_stream, write_stream):
        await app.run(
            read_stream,
            write_stream,
            app.create_initialization_options()
        )

if __name__ == "__main__":
    asyncio.run(main())




