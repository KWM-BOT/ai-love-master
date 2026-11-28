package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbacks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/18/21:47
 * @Description:
 */
@Configuration
public class ToolRegistration {

    @Bean
    public ToolCallback[] allTools() {
        DownloadResourceTool downloadResourceTool = new DownloadResourceTool();
        FileOperationTool fileOperationTool = new FileOperationTool();
        NetworkQueryTool networkQueryTool = new NetworkQueryTool();
        PdfToolService pdfToolService = new PdfToolService();
        TerminalCommandTool terminalCommandTool = new TerminalCommandTool();
        Weathertool weathertool = new Weathertool();
        WebPageParserTool webPageParserTool = new WebPageParserTool();
        TerminateTool terminateTool = new TerminateTool();

        return ToolCallbacks.from(
                downloadResourceTool,
                terminateTool,
                fileOperationTool,
                networkQueryTool,
                pdfToolService,
                terminalCommandTool,
                weathertool,
                webPageParserTool
        );


    }

}
