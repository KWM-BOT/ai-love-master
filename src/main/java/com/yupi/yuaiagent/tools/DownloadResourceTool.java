package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DownloadResourceTool {

    // 写死的资源保存路径
    private static final String DOWNLOAD_PATH = System.getProperty("user.dir") + "/Download/";

    @Tool(description = "下载网络资源到本地文件(路径固定)")
    public String downloadResource(
            @ToolParam(description = "资源URL地址") String url,
            @ToolParam(description = "保存的文件名") String fileName) {

        try {
            // 创建固定的下载目录
            File downloadDir = new File(DOWNLOAD_PATH);
            if (!downloadDir.exists()) {
                downloadDir.mkdirs();
            }

            // 如果没有提供文件名，则从URL中提取
            if (fileName == null || fileName.isEmpty()) {
                fileName = extractFileNameFromUrl(url);
                if (fileName == null || fileName.isEmpty()) {
                    fileName = "download_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                }
            }

            String filePath = DOWNLOAD_PATH + fileName;

            // 建立连接
            URL resourceUrl = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) resourceUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000); // 10秒连接超时
            connection.setReadTimeout(30000);    // 30秒读取超时

            // 检查响应码
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return "Download failed with HTTP response code: " + responseCode;
            }

            // 下载文件
            try (InputStream inputStream = connection.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(filePath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                long totalBytes = 0;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    totalBytes += bytesRead;
                }

                return "Download successful. File saved to: " + filePath + ", Size: " + totalBytes + " bytes";
            }

        } catch (Exception e) {
            return "Download failed: " + e.getMessage();
        }
    }

    @Tool(description = "下载文本内容并返回")
    public String downloadTextContent(
            @ToolParam(description = "文本资源URL地址") String url) {

        try {
            URL resourceUrl = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) resourceUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(30000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return "Download failed with HTTP response code: " + responseCode;
            }

            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }

            return content.toString();

        } catch (Exception e) {
            return "Download failed: " + e.getMessage();
        }
    }

    /**
     * 从URL中提取文件名
     */
    private String extractFileNameFromUrl(String url) {
        try {
            String path = new URL(url).getPath();
            int lastSlashIndex = path.lastIndexOf('/');
            if (lastSlashIndex >= 0 && lastSlashIndex < path.length() - 1) {
                return path.substring(lastSlashIndex + 1);
            }
        } catch (Exception e) {
            // 忽略异常，返回null
        }
        return null;
    }
}
