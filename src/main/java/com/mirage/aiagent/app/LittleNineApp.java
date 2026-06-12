package com.mirage.aiagent.app;

import com.mirage.aiagent.advisor.MirageLogAdvisor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.PostgresChatMemoryRepositoryDialect;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * @description: 智能AI伴侣应用
 * @author: JOtiancheng
 * @date: 2026-06-05 17:49
 */
@Component
@Slf4j
public class LittleNineApp {


    private ChatClient chatClient;

    @Autowired
    private ChatModel dashboardChatModel;

    @Value("classpath:/prompts/nine-sys-prompt.md")
    private Resource systemResource;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ChatMemory postgreChatMemory;

    @PostConstruct
    public void init() {

        this.chatClient = ChatClient.builder(dashboardChatModel)
                .defaultSystem(systemResource)
                // .defaultAdvisors(SimpleLoggerAdvisor.builder().build())
                .defaultAdvisors(
                        new MirageLogAdvisor(),
                        MessageChatMemoryAdvisor.builder(postgreChatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
                        )
                .build();
    }


    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        // log.info("do chat content: {}", content);
        return content;

    }

    /**
     * 流式输出聊天
     * @param message 消息
     * @param chatId 会话id
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        Flux<String> content = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
        return content;
    }
}
