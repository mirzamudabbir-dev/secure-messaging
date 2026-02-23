package com.example.securemessaging.repository;

import com.example.securemessaging.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByReceiverUsernameAndDeliveredFalseOrderByTimestampAsc(String receiver);
}
