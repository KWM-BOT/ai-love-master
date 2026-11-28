package com.yupi.yuaiagent.demo.invoke;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/12/11:31
 * @Description:
 */
/*
* springAI框架调用AI大模型
* */
@Component
public class SpringAiInvoke implements CommandLineRunner {
    @Resource
    private ChatModel dashscopechatModel;


    @Override
    public void run(String... args) throws Exception {
        AssistantMessage assistantMessage = dashscopechatModel.call(new Prompt("你好我是邝文明"))
                .getResult()
                .getOutput();

        System.out.println(assistantMessage.getText());


    }
}
