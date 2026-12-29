package com.wangping.red_wangping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stat_counter")
public class StatCounter {
    @Id
    @Column(name = "counter_key", nullable = false, length = 64)
    private String counterKey;

    @Column(nullable = false)
    private Long value = 0L;

    public String getCounterKey() { return counterKey; }
    public void setCounterKey(String counterKey) { this.counterKey = counterKey; }
    public Long getValue() { return value; }
    public void setValue(Long value) { this.value = value; }
}