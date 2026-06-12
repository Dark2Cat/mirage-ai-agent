package com.mirage.imagesearch.mcpserver;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MirageImageSearchMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MirageImageSearchMcpServerApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider imageSearchTools(ImagesSearchTool imagesSearchTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(imagesSearchTool)
                .build();
    }
}
