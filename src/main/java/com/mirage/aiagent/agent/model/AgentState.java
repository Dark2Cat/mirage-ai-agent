package com.mirage.aiagent.agent.model;

/**
 * @description: 智能体执行状态的枚举类
 * @author: JOtiancheng
 * @date: 2026-05-31 21:32
 */
public enum AgentState {
    /**
     * 空闲状态
     */
    IDLE,
    /**
     * 执行中状态
     */
    RUNNING,
    /**
     * 已完成状态
     */
    FINISHED,
    /**
     * 错误状态
     */
    ERROR
}
