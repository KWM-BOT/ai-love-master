package com.yupi.yuaiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class NetworkQueryTool {

    private final HttpClient httpClient;

    public NetworkQueryTool() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Tool(description = "Perform a network query to fetch data from a URL")
    public String fetchDataFromUrl(
            @ToolParam(description = "The URL to fetch data from") String url,
            @ToolParam(description = "HTTP method to use (GET, POST, etc.)") String method) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .method(method, HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                return "Error: Received HTTP status code " + response.statusCode();
            }
        } catch (Exception e) {
            return "Error fetching data: " + e.getMessage();
        }
    }
}
