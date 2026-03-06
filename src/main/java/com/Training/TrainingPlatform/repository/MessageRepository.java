package com.Training.TrainingPlatform.repository;

import com.Training.TrainingPlatform.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
            SELECT m FROM Message m
            WHERE (m.sender.id = :firstUser AND m.recipient.id = :secondUser)
               OR (m.sender.id = :secondUser AND m.recipient.id = :firstUser)
            ORDER BY m.sentAt ASC
            """)
    List<Message> findConversation(@Param("firstUser") Long firstUser, @Param("secondUser") Long secondUser);
}
