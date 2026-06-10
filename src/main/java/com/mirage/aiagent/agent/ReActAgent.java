package com.mirage.aiagent.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 基于ReAct 的Reason and Action 来控制智能体的思考和执行
 * @author: JOtiancheng
 * @date: 2026-06-06 18:39
 */

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{

    /**
     * 处理当前状态并决定下一步行动
     * @return 是否需要执行行动，true表示需要执行，false表示不需要执行
     */
    public abstract boolean think();

    /**
     * 执行当前状态的行动
     * @return 行动结果
     */
    public abstract String act();

    /**
     * 执行单个步骤：思考和行动
     * @return 步骤执行结果
     */
    @Override
    public String step() {
        try {
            // 先思考，再执行
            boolean shouldAct = think();
            if (!shouldAct) {
                return "思考完成 - 无需执行";
            }
            // 执行行动
            return act();
        } catch (Exception e) {
            e.printStackTrace();
            return "步骤执行失败：" + e.getMessage();
        }
    }
}
