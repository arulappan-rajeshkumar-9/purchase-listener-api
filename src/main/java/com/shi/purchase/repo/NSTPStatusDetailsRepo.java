package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.NSTPBatchChild;

public interface NSTPStatusDetailsRepo extends JpaRepository<NSTPBatchChild, Long> {

}
