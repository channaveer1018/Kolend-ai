
package com.example.kolend_ai.approval;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;

    public ApprovalService(ApprovalRepository approvalRepository) {
        this.approvalRepository = approvalRepository;
    }

    public ApprovalRequest createRequest(
            String userId,
            String action,
            String description) {

        if (action == null || action.isBlank()
                || description == null || description.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Action and description are required");
        }

        ApprovalRequest request = new ApprovalRequest();
        request.setUserId(userId);
        request.setAction(action);
        request.setDescription(description);
        request.setStatus("PENDING");

        return approvalRepository.save(request);
    }

    public List<ApprovalRequest> getRequests(String userId) {
        return approvalRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    public ApprovalRequest approveRequest(String id, String userId) {
        ApprovalRequest request = getOwnedRequest(id, userId);

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request is not pending");
        }

        request.setStatus("APPROVED");
        return approvalRepository.save(request);
    }

    public ApprovalRequest rejectRequest(String id, String userId) {
        ApprovalRequest request = getOwnedRequest(id, userId);

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request is not pending");
        }

        request.setStatus("REJECTED");
        return approvalRepository.save(request);
    }

    private ApprovalRequest getOwnedRequest(String id, String userId) {
        return approvalRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Approval request not found"));
    }
}
