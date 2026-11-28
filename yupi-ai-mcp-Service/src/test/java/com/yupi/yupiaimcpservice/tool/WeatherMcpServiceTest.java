package com.yupi.yupiaimcpservice.tool;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/19/14:19
 * @Description:
 */
@Slf4j
@SpringBootTest
class WeatherMcpServiceTest {

    @Autowired
    private ImageSearchTool imageSearchTool;

    @Test
    void getWeather() {
        String result = imageSearchTool.searchImage("computer");
        System.out.println(result);
        Assertions.assertNotNull(result);
    }
}