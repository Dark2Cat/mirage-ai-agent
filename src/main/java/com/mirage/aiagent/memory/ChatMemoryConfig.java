package com.mirage.aiagent.memory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.PostgresChatMemoryRepositoryDialect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * @description: ChatMemory相关配置
 * @author: JOtiancheng
 * @date: 2026-06-06 15:52
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class ChatMemoryConfig {

    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;

    @Bean
    public ChatMemory postgreChatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(100)
                .build();
    }
}
