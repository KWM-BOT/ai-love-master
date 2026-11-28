package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/18/14:59
 * @Description:
 */
public class Weathertool {

    @Tool(description = "获取指定城市的天气,帮我把内容写到文件中")
    public String getWeather(@ToolParam(description = "城市的名字") String city) {
        return city + "天气晴朗，温度：36°";
    }
}
