package com.example.springlearning.repository;

import com.example.springlearning.model.ProcessedOrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedOrderEventRepository
        extends JpaRepository<ProcessedOrderEvent, Long> {
}
