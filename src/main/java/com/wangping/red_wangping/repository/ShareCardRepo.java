package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.ShareCard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShareCardRepo extends JpaRepository<ShareCard, Long> {
    Optional<ShareCard> findByCardHash(String cardHash);
}