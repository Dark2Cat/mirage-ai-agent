package com.mirage.aiagent.tools;

import org.springframework.ai.tool.annotation.Tool;

/**
 * @description: 停止工具, 让AI智能体停止工作
 * @author: JOtiancheng
 * @date: 2026-06-06 18:20
 */
public class TerminateTool {
    @Tool(description = """
            Terminate the interaction when the request is met OR if the assistant cannot proceed futher with the task.
            When you have finished all the tasks, call this tool to end the work.
            """)
    public String doTerminate() {
        return "任务结束";
    }
}
