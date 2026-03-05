package com.alumni.network.repository;

import com.alumni.network.model.Alumni;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface AlumniRepository extends MongoRepository<Alumni, String> {
    Optional<Alumni> findByEmail(String email);
    List<Alumni> findByMentorshipAvailable(Boolean available);
}
