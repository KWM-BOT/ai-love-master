package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import java.io.IOException;


public class WebPageParserTool {

    @Tool(description = "解析网页内容，提取标题和正文")
    public String parseWebPage(
            @ToolParam(description = "网页URL地址") String url,
            @ToolParam(description = "是否只提取文本内容，默认为true") boolean textOnly) {
        try {
            Document document = Jsoup.connect(url).get();
            if (textOnly) {
                return "Title: " + document.title() + "\n\nContent: " + document.body().text();
            } else {
                return "Title: " + document.title() + "\n\nHTML: " + document.html();
            }
        } catch (IOException e) {
            return "Error parsing webpage: " + e.getMessage();
        }
    }

    @Tool(description = "提取网页中的特定元素")
    public String extractElement(
            @ToolParam(description = "网页URL地址") String url,
            @ToolParam(description = "CSS选择器") String selector) {
        try {
            Document document = Jsoup.connect(url).get();
            return document.select(selector).text();
        } catch (Exception e) {
            return "Error extracting element: " + e.getMessage();
        }
    }
}
