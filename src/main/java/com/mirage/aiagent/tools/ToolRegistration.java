package com.mirage.aiagent.tools;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description: 工具注册类
 * @author: JOtiancheng
 * @date: 2026-05-27 19:04
 */
@Configuration
public class ToolRegistration {

    @Value("${searchapi.api-key:}")
    private String apiKey;

    @Bean
    public ToolCallback[] allTools() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        WebScrapeTool webScrapeTool = new WebScrapeTool();
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        ResourceDownLoadTool resourceDownLoadTool = new ResourceDownLoadTool();
        PDFGenerateTool pdfGenerateTool = new PDFGenerateTool();
        WebSearchTool webSearchTool = new WebSearchTool(apiKey);
        TerminateTool terminateTool = new TerminateTool();

        return ToolCallbacks.from(
                webScrapeTool,
                fileOperationTool,
                terminalOperationTool,
                resourceDownLoadTool,
                pdfGenerateTool,
                webSearchTool,
                terminateTool
        );
    }
}
