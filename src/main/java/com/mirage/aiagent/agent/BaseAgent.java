package com.mirage.aiagent.agent;

import com.mirage.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @description: 智能体基类，抽象基础代理类，用于管理代理状态和执行流程
 * @author: JOtiancheng
 * @date: 2026-06-06 18:38
 */
@Data
@Slf4j
public abstract class BaseAgent {

    // 核心属性
    private String name;

    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 智能体当前状态
    private AgentState state = AgentState.IDLE;

    // 执行步骤控制
    private int maxSteps = 10;
    private int currentStep = 0;

    // LLM 大模型
    private ChatClient chatClient;

    // 会话记忆(需要自主维护的消息上下文)
    private List<Message> messageList = new ArrayList<>();


    /**
     * 运行智能体
     * @param userPrompt
     * @return
     */
    public String run(String userPrompt) {
        // 1. 基础校验
        if (state != AgentState.IDLE) {
            throw new RuntimeException("智能体正在运行中，请稍后再试");
        }

        if (userPrompt == null || userPrompt.trim().isEmpty()) {
            throw new RuntimeException("请输入有效的用户提示词");
        }

        // 2. 修改执行状态，防止重复执行
        state = AgentState.RUNNING;

        // 3. 记录消息上下文
        messageList.add(new UserMessage(userPrompt));

        // 保存结果列表
        List<String> resultList = new ArrayList<>();

        try {
            // 4. 执行循环
            for (int i = 0; i < maxSteps && this.state != AgentState.FINISHED; i++) {
                currentStep++;
                log.info("执行第 {}/{} 步....", currentStep, maxSteps);
                String stepRes = step();
                String result = "Step: " + currentStep + ":\n" + stepRes;
                resultList.add(result);
            }

            if (currentStep >= maxSteps) {
                this.state = AgentState.FINISHED;
                resultList.add("任务已结束，当前步骤已超过最大步骤数: " + maxSteps);
            }
            return String.join("\n", resultList);
        } catch (Exception e) {
            this.state = AgentState.ERROR;
            log.error("智能体运行出现错误: " + e.getMessage(), e);
            return "智能体运行出现错误: " + e.getMessage();
        } finally {
            // 清理资源
            clear();
        }
    }

    /**
     * 运行智能体
     * @param userPrompt
     * @return
     */
    public SseEmitter runStream(String userPrompt) {
        // 1. 创建 SSEEmitter
        SseEmitter emitter = new SseEmitter(300000L);

        // 2. 使用线程异步处理，防止进行阻塞
        CompletableFuture.runAsync(() -> {
            try {
                // 基础校验
                if (state != AgentState.IDLE) {
                    emitter.send("智能体正在运行中，请稍后再试");
                    emitter.complete();
                }

                if (userPrompt == null || userPrompt.trim().isEmpty()) {
                    emitter.send("请输入有效的用户提示词");
                    emitter.complete();
                }
            } catch (IOException e) {
                emitter.completeWithError(e);
            }

            // 修改执行状态，防止重复执行
            state = AgentState.RUNNING;

            // 记录消息上下文
            messageList.add(new UserMessage(userPrompt));

            // 保存结果列表
            List<String> resultList = new ArrayList<>();

            try {
                for (int i = 0; i < maxSteps && this.state != AgentState.FINISHED; i++) {
                    currentStep++;
                    log.info("Executing step {}/{}", currentStep, maxSteps);
                    String stepResult = step();
                    String result = "Step " + currentStep + ": " + stepResult;
                    resultList.add(result);
                    // 输出当前每一步的结果到sse
                    emitter.send(result);
                }

                if (currentStep >= maxSteps) {
                    this.state = AgentState.FINISHED;
                    resultList.add("任务已结束，当前步骤已超过最大步骤数: " + maxSteps);
                    emitter.send("任务已结束，当前步骤已超过最大步骤数: " + maxSteps);
                }
                emitter.complete();
            } catch (Exception e) {
                this.state = AgentState.ERROR;
                log.error("智能体运行出现错误: " + e.getMessage(), e);
                try {
                    emitter.send("智能体运行出现错误: " + e.getMessage());
                    emitter.complete();
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            } finally {
                clear();
            }
        });

        // 设置超时回调
        emitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.clear();
            log.info("SSE连接已超时");
        });

        // 设置完成回调
        emitter.onCompletion(() -> {
            if (this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            log.info("SSE连接已关闭");
            this.clear();
        });

        return emitter;

    }

    /**
     * 定义单个步骤
     * @return
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void clear() {
        // 子类可以重写该方法清理资源
    }

}
