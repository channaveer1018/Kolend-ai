
package com.example.kolend_ai.agent;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/execute")
    public Map<String, String> execute(
            @RequestBody Map<String, String> request) {

        String instruction = request.get("instruction");

        if (instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException(
                    "Instruction cannot be empty");
        }

        String result = agentService.processInstruction(instruction);

        return Map.of("result", result);
    }
}
