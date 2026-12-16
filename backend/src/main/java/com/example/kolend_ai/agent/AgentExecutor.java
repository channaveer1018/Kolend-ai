
package com.example.kolend_ai.agent;

import org.springframework.stereotype.Service;

@Service
public class AgentExecutor {

    public String execute(String plan) {

        if (plan == null || plan.isBlank()) {
            return "Execution failed: No valid plan provided.";
        }

        // For now, return the plan.
        // Actual tool execution will be implemented later.

        return "Agent plan received successfully.\n\n" + plan;
    }
}
