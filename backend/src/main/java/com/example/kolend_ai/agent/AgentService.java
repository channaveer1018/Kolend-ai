
package com.example.kolend_ai.agent;

import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final AgentPlanner agentPlanner;
    private final AgentExecutor agentExecutor;

    public AgentService(
            AgentPlanner agentPlanner,
            AgentExecutor agentExecutor) {

        this.agentPlanner = agentPlanner;
        this.agentExecutor = agentExecutor;
    }

    public String processInstruction(String userMessage) {

        // Step 1: Generate a plan
        String plan = agentPlanner.createPlan(userMessage);

        // Step 2: Pass the plan to executor
        return agentExecutor.execute(plan);
    }
}
