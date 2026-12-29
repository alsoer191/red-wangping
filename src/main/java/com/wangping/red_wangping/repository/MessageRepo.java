package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepo extends JpaRepository<Message, Long> {
    List<Message> findTop10ByStatusOrderByCreatedAtDesc(String status);

    List<Message> findAllByOrderByCreatedAtDesc();

    List<Message> findByStatusOrderByCreatedAtDesc(String status);

    /** 当天该用户是否已提交过某类型（用于「每天一次」限制） */
    boolean existsByUserKeyAndMsgTypeAndCreatedAtGreaterThanEqual(String userKey, String msgType, LocalDateTime since);
}