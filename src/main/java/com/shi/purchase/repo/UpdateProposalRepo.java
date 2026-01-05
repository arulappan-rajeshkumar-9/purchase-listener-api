package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.UpdateProposals;

public interface UpdateProposalRepo extends JpaRepository<UpdateProposals, Long> {

}
