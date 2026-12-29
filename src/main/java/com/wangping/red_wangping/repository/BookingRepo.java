package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepo extends JpaRepository<Booking, Long> {
}