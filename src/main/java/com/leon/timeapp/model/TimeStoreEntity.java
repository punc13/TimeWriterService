package com.leon.timeapp.model;


import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "time_store", schema = "time_service")
public class TimeStoreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "times", columnDefinition = "timestamptz[]")
    private List<Instant> times;

    public TimeStoreEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<Instant> getTimes() {
        return times;
    }

    public void setTimes(List<Instant> times) {
        this.times = times;
    }

    @Override
    public String toString() {
        return "TimeStoreEntity{" +
                "id=" + id +
                ", times=" + times +
                '}';
    }
}
