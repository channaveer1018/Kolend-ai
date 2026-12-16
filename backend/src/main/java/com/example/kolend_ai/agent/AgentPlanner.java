
package com.example.kolend_ai.agent;

import org.springframework.stereotype.Service;

import com.example.kolend_ai.ai.AIService;

@Service
public class AgentPlanner {

    private final AIService aiService;

    public AgentPlanner(AIService aiService) {
        this.aiService = aiService;
    }

    public String createPlan(String userMessage) {

        String prompt = """
                You are the planning engine of KOLEND AI.

                Analyze the user's instruction.

                Identify:
                1. User's objective.
                2. Actions required.
                3. Tools that may be needed.
                4. Whether user approval may be required.

                Do not execute any action.
                Only create a clear plan.

                User instruction:
                """ + userMessage;

        return aiService.generateResponse(prompt);
    }
}
