package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.bancs.entity.PaymentHisBancs;

public interface PaymentHisRepo extends JpaRepository<PaymentHisBancs, Long> {

}
