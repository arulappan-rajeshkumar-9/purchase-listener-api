package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shi.purchase.bancs.entity.GetEmiBalanceAmt;

@Repository
public interface GetEmiBalanceAmtRepo extends JpaRepository<GetEmiBalanceAmt, Long> {

}
