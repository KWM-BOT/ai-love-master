package com.yupi.yuaiagent.controller;

import com.yupi.yuaiagent.app.LoveApp;
import jakarta.annotation.Resource;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/24/11:14
 * @Description:
 */
@RestController
@RequestMapping("/chat")
public class AiController {


    @Resource
    private LoveApp loveApp;
    // 流式输出
    @GetMapping(value = "/love_app",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> dochatWithLoveApp(String message,String chatId){
        return loveApp.dochatWithStream(message,chatId);
    }
}
