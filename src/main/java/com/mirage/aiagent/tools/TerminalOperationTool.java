package com.mirage.aiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * @description: 命令行操作工具
 * @author: JOtiancheng
 * @date: 2026-06-06 18:14
 */
public class TerminalOperationTool {
    @Tool(description = "在终端执行命令行操作并返回操作结果")
    public String executeCommand(@ToolParam (description = "要在终端命令行执行的命令") String command) {
        // 读取进程的输出和错误信息
        StringBuilder output = new StringBuilder();

        Process process;
        try {
            process = Runtime.getRuntime().exec(command);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))){
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                output.append("命令行执行失败，错误码：").append(exitCode);
            }

            return output.toString();
        } catch (Exception e) {
            return "命令行执行失败：" + e.getMessage();
        }
    }
}
