package com.yupi.yuaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/12/11:03
 * @Description:
 */

// 通过http形式来调用ai
public class HttpAiInvoke {
    public static void main(String[] args) {
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
        String apiKey = TestApiKey.APT_KEY; // 从环境变量读取 API Key

        JSONObject body = new JSONObject();
        body.set("model", "qwen-plus");

        JSONObject input = new JSONObject();
        JSONArray messages = new JSONArray();
        messages.add(new JSONObject().set("role", "system").set("content", "You are a helpful assistant."));
        messages.add(new JSONObject().set("role", "user").set("content", "你是谁？"));
        input.set("messages", messages);
        body.set("input", input);

        JSONObject parameters = new JSONObject();
        parameters.set("result_format", "message");
        body.set("parameters", parameters);

        HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())
                .execute();

        System.out.println(response.body());
    }

}
