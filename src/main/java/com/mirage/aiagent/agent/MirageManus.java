package com.mirage.aiagent.agent;

import com.mirage.aiagent.advisor.MirageLogAdvisor;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

/**
 * @description: 超级智能体，拥有自主规划能力，可以直接使用
 * @author: JOtiancheng
 * @date: 2026-06-06 18:41
 */
@Component
public class MirageManus extends ToolCallAgent{

    public MirageManus(ToolCallback[] allTools, ChatModel dashscopeChatModel, VectorStore vectorStore, ChatMemory postgreChatMemory) {
        super(allTools);
        this.setName("MirageManus");
        String SYSTEM_PROMPT = """
                You are MirageManus, an all-capable AI assistant, aimed at resolving any task presented by the user.
                You have various tools at your disposal that you can call upon to efficiently complete complex requests.
                """;
        this.setSystemPrompt(SYSTEM_PROMPT);

        String NEXT_STEP_PROMPT = """
                Based on user needs, proactively select the most appropriate tool or combination of tools.
                For complex tasks, you can break down the problem and use different tools step by step to solve it.
                After using each tool, clearly explain the execution results and suggest the next steps.
                If you want to stop the interaction at any point, use the `terminate` tool/function call.
                """;
        this.setNextStepPrompt(NEXT_STEP_PROMPT);
        this.setMaxSteps(20);

        // 初始化AI 对话客户端
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(
                        new MirageLogAdvisor(),
                        MessageChatMemoryAdvisor.builder(postgreChatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
                ).build();
        this.setChatClient(chatClient);
    }
}
