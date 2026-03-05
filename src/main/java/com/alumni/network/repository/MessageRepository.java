package com.alumni.network.repository;

import com.alumni.network.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {
    @Query("{ $or: [ " +
           "{ $and: [ { 'senderId': ?0 }, { 'senderType': ?1 }, { 'receiverId': ?2 }, { 'receiverType': ?3 } ] }, " +
           "{ $and: [ { 'senderId': ?2 }, { 'senderType': ?3 }, { 'receiverId': ?0 }, { 'receiverType': ?1 } ] } " +
           "] }")
    List<Message> findChatHistory(String user1Id, String user1Type, String user2Id, String user2Type);
}
