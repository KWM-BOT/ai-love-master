package com.yupi.yuaiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/12/11:43
 * @Description:
 */
public class Langchain4jInvoke {
    public static void main(String[] args) {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
                .apiKey(TestApiKey.APT_KEY)
                .modelName("qwen-max")
                .build();
        String chat = qwenChatModel.chat("我是邝文明，跟着鱼皮写ai智能体项目");
        System.out.println(chat);
    }
}
