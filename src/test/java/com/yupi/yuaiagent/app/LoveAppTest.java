package com.yupi.yuaiagent.app;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.UUID;


/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/12/16:27
 * @Description:
 */
@Slf4j
@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;
    @Test
    void dochat() {
        String chatID = UUID.randomUUID().toString();

        // 第一轮
        String message = "北京的天气怎么样呢";
        String answer = loveApp.dochat(message,chatID);
        Assertions.assertNotNull(answer);

//        //第二轮
//        message = "我更加爱小美";
//        answer = loveApp.dochat(message,chatID);
//        Assertions.assertNotNull(answer);
//
//        //第三轮
//        message = "我的恋人是谁来着，我刚刚跟你说过了";
//        answer = loveApp.dochat(message,chatID);
//        Assertions.assertNotNull(answer);



    }

    @Test
    void dochatWithReport() {
        String chatID = UUID.randomUUID().toString();
//         第一轮
        String message = "你好，我是邝文明,我想让另一半爱我，我不知道该如何做";
        LoveApp.LoveReport loveReport = loveApp.dochatWithReport(message, chatID);
        Assertions.assertNotNull(loveReport);
    }

    @Test
    void doChatWithRAG() {
        String chatID = UUID.randomUUID().toString();
//         第一轮
        String message = "你好，我是邝文明,我现在单身，你觉得理想的情侣应该具备哪些优点";
        String loveAppRAG = loveApp.doChatWithRAG(message, chatID);
        Assertions.assertNotNull(loveAppRAG);
    }

    @Test
    void doChatWithTool() {
        String chatID = UUID.randomUUID().toString();
//         第一轮
        String message = "帮我搜索一些哄另一半开心的图片";
        String answer =  loveApp.doChatWithTool(message, chatID);
        System.out.println(answer);
        Assertions.assertNotNull(answer);

    }
}