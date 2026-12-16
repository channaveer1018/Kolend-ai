
package com.example.kolend_ai.approval;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ApprovalRepository
        extends MongoRepository<ApprovalRequest, String> {

    List<ApprovalRequest> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<ApprovalRequest> findByIdAndUserId(
            String id, String userId);
}
