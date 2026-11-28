package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.InputStreamReader;

@Component
public class TerminalCommandTool {

    @Tool(description = "执行Windows终端命令并返回结果")
    public String executeCommand(
            @ToolParam(description = "要执行的Windows终端命令") String command,
            @ToolParam(description = "命令执行超时时间(秒)，默认30秒") Long timeoutSeconds) {
        
        if (timeoutSeconds == null) {
            timeoutSeconds = 30L;
        }
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
            Process process = processBuilder.start();
            
            // 等待进程结束或超时
            if (timeoutSeconds > 0) {
                process.waitFor(timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS);
                if (process.isAlive()) {
                    process.destroyForcibly();
                    return "Command execution timed out after " + timeoutSeconds + " seconds";
                }
            } else {
                process.waitFor();
            }
            
            // 读取标准输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            
            // 读取错误输出
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            StringBuilder errorOutput = new StringBuilder();
            String errorLine;
            while ((errorLine = errorReader.readLine()) != null) {
                errorOutput.append(errorLine).append("\n");
            }
            
            int exitCode = process.exitValue();
            if (exitCode != 0 && errorOutput.length() > 0) {
                return "Command failed with exit code " + exitCode + ":\n" + errorOutput.toString();
            }
            
            return output.toString().isEmpty() ? "Command executed successfully (no output)" : output.toString();
            
        } catch (Exception e) {
            return "Error executing Windows command: " + e.getMessage();
        }
    }
}
