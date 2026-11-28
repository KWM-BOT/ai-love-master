package com.yupi.yupiaimcpservice;

import com.yupi.yupiaimcpservice.tool.ImageSearchTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class YupiAiMcpServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(YupiAiMcpServiceApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider weatherTool(ImageSearchTool imageSearchTool){
        return MethodToolCallbackProvider.builder()
                .toolObjects(imageSearchTool)
                .build();
    }

}
