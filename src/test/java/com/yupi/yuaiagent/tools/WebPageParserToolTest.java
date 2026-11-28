package com.yupi.yuaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/18/18:43
 * @Description:
 */
class WebPageParserToolTest {

    @Test
    void parseWebPage() {
        WebPageParserTool tool = new WebPageParserTool();
        String url = "https://www.codefather.cn";
        String result = tool.parseWebPage(url,true);
        System.out.println(result);
        assertNotNull(result);
    }
}