package com.alumni.network.repository;

import com.alumni.network.model.ConnectionRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ConnectionRequestRepository extends MongoRepository<ConnectionRequest, String> {
    List<ConnectionRequest> findByStudentId(String studentId);
    List<ConnectionRequest> findByAlumniId(String alumniId);
    Optional<ConnectionRequest> findByStudentIdAndAlumniIdAndStatus(String studentId, String alumniId, String status);
}
