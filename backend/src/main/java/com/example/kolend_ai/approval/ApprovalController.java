
package com.example.kolend_ai.approval;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.kolend_ai.user.User;
import com.example.kolend_ai.user.UserService;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final UserService userService;

    public ApprovalController(
            ApprovalService approvalService,
            UserService userService) {

        this.approvalService = approvalService;
        this.userService = userService;
    }

    @PostMapping
    public ApprovalRequest createRequest(
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName());

        return approvalService.createRequest(
                user.getId(),
                request.get("action"),
                request.get("description"));
    }

    @GetMapping
    public List<ApprovalRequest> getRequests(
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName());

        return approvalService.getRequests(user.getId());
    }

    @PutMapping("/{id}/approve")
    public ApprovalRequest approveRequest(
            @PathVariable String id,
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName());

        return approvalService.approveRequest(
                id, user.getId());
    }

    @PutMapping("/{id}/reject")
    public ApprovalRequest rejectRequest(
            @PathVariable String id,
            Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName());

        return approvalService.rejectRequest(
                id, user.getId());
    }
}
