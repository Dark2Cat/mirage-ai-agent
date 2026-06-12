package com.mirage.aiagent.controller;

import com.mirage.aiagent.agent.MirageManus;
import com.mirage.aiagent.app.LittleNineApp;
import jakarta.annotation.Resource;
import kotlin.RequiresOptIn;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

/**
 * @description: ai接口类
 * @author: JOtiancheng
 * @date: 2026-06-12 16:13
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private LittleNineApp littleNineApp;

    @Resource
    private ToolCallback[] allTools;

    @Resource
    private ChatModel dashscopeChatModel;

    @Resource
    private VectorStore vectorStore;

    @Resource
    private ChatMemory postgreChatMemory;

    @GetMapping("/little_nine/chat/sync")
    public String doChatWithLittleNineSync(String message, String chatId) {
        return littleNineApp.doChat(message, chatId);
    }

    @GetMapping(value = "/little_nine/chat/sse", produces = TEXT_EVENT_STREAM_VALUE)
    public Flux< String> doChatWithLittleNineSse(String message, String chatId) {
        return littleNineApp.doChatByStream(message, chatId);
    }

    /**
     * 和智能体聊天
     * @param prompt
     * @return
     */
    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String prompt) {
        MirageManus manus = new MirageManus(allTools, dashscopeChatModel, vectorStore, postgreChatMemory);
        return manus.runStream(prompt);
    }
}
