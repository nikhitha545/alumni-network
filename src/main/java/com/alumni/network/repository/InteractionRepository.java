package com.alumni.network.repository;

import com.alumni.network.model.Interaction;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InteractionRepository extends MongoRepository<Interaction, String> {
}
