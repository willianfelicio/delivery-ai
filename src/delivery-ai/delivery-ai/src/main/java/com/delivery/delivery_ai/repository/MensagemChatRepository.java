package com.delivery.delivery_ai.repository;

import com.delivery.delivery_ai.model.MensagemChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MensagemChatRepository extends JpaRepository<MensagemChat, Long>{
}
