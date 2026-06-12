package com.fu.fuaiagent.app.agent;

import com.fu.fuaiagent.app.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent{

    /**
     * 思考
     * 处理当前状态并决定受否执行下一步行动
     * @return true: 执行下一步行动，false: 不执行下一步行动
     */
    public abstract boolean think();
    /**
     * 执行
     * 执行下一步行动
     * @return 执行结果
     */
    public abstract String act();
    /**
     * 步骤
     * 思考和执行
     * @return 步骤的结果
     */
    @Override
    public String step() {
        try {
            boolean shouldAct = think();

            if (!shouldAct) {
                if (getState() == AgentState.FINISHED) {
                    return getFinalAnswer();
                }

                if (getState() == AgentState.ERROR) {
                    return "Agent error";
                }
                throw new IllegalStateException(
                        "think() returned false without setting terminal state"
                );
            }

            return act();

        } catch (Exception e) {
            setState(AgentState.ERROR);
            log.error("Step execution failed", e);
            return "Error: " + e.getMessage();
        }
    }
}

