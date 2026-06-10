package com.mirage.aiagent.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.mirage.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @description: 工具调用层, 处理工具调用的基础代理类，具体实现了think和act方法，可以用作创建实例的父类
 * @author: JOtiancheng
 * @date: 2026-06-06 18:41
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {
    // 可用的工具列表
    private ToolCallback[] availableTools;

    // 保存工具调用的响应信息（要调用的工具信息）
    private ChatResponse toolCallResponse;

    // 工具调用管理者
    private ToolCallingManager toolCallingManager;

    // 工具调用上下文，禁用自动配置，使用手动配置调用
    private ChatOptions chatOptions;


    public ToolCallAgent(ToolCallback[] availableTools) {
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();
        this.chatOptions = DashScopeChatOptions.builder()
                // 禁用内部工具执行
                .internalToolExecutionEnabled(false)
                .build();
    }

    /**
     * 处理当前状态，并决定下一步行动
     * @return
     */
    @Override
    public boolean think() {
        // 校验提示词，并拼接用户提示词
        List<Message> messages = getMessageList();
        String nextStepPrompt = getNextStepPrompt();
        if (StrUtil.isNotBlank(nextStepPrompt)) {
            UserMessage userMessage = new UserMessage(nextStepPrompt);
            messages.add(userMessage);
        }

        // 调用ai 大模型， 获取结果
        Prompt prompt = new Prompt(messages, chatOptions);
        try {
            ChatResponse response = getChatClient()

                    .prompt(prompt)
                    .system(getSystemPrompt())
                    .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, UUID.randomUUID().toString()))
                    .toolCallbacks(availableTools)
                    .call()
                    .chatResponse();

            // 记录响应，用于之后的act
            this.toolCallResponse = response;

            // 解析工具调用结果，获取要调用的工具信息
            // 助手信息
            AssistantMessage assistantMessage = response.getResult().getOutput();
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            // 输入提示信息
            String text = assistantMessage.getText();
            log.info(getName() + " thinking: {}", text);
            log.info(getName() + " 选择了一下工具：{} ", toolCalls);

            // 获取工具调用信息
            String toolCallInfo = toolCalls.stream()
                    .map(toolCall -> String.format("工具名称：%s, 工具参数：%s", toolCall.name(), toolCall.arguments()))
                    .collect(Collectors.joining("\n"));

            log.info("工具调用信息：{}", toolCallInfo);

            // 如果不需要调用工具，返回false
            if (toolCalls.isEmpty()) {
                // 无需工具调用时，记录助手信息
                messages.add(assistantMessage);
                return false;
            } else {
                return true;
            }
        } catch (Exception e) {
            log.error(getName() + "Error thinking: {}" , e.getMessage());
            messages.add(new AssistantMessage("Error thinking: " + e.getMessage()));
            return false;
        }
    }

    /**
     * 执行工具调用, 并处理结果
     * @return
     */
    @Override
    public String act() {
        if (!toolCallResponse.hasToolCalls()) {
            return "无工具调用";
        }
        Prompt prompt = new Prompt(getMessageList(), chatOptions);

        // 执行工具调用
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallResponse);
        // 记录消息上下文
        setMessageList(toolExecutionResult.conversationHistory());
        // 获取最新一条信息
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());

        // 判断是否使用了终止工具
        boolean terminate = toolResponseMessage.getResponses()
                .stream()
                .anyMatch(toolResponse -> toolResponse.name().equals("doTerminate"));

        if (terminate) {
            // 修改agent 状态
            setState(AgentState.FINISHED);

        }

        String results = toolResponseMessage.getResponses()
                .stream()
                .map(toolResponse -> String.format("工具名称：%s, 工具结果：%s", toolResponse.name(), toolResponse.responseData()))
                .collect(Collectors.joining("\n"));

        log.info(getName() + "工具调用结果：{}", results);

        return results;
    }
}
