package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.shi.purchase.bancs.entity.BancsEMIResponse;

@Repository
public interface BancsEMIResponseRepo extends JpaRepository<BancsEMIResponse, Long> {

}
