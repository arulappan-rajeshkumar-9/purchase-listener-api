package com.shi.purchase.bancs.dao;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;

@Transactional
@Repository
public class GenerateProposalDAO extends ShiAbstractDAO<GenerateProposalEntity> {
	
	private static final Logger logger = LoggerFactory.getLogger(GenerateProposalDAO.class);
	
	@Autowired
	private GenerateProposalRepo	repository;
	
	public GenerateProposalDAO( GenerateProposalRepo repository ) {

		super( repository );
		this.repository = repository;
	}
	
	public List<GenerateProposalEntity> findByProposalNumberIsNotNullAndSourceSystemNotAndLeadIdIn(List<String> leadIds) {

		logger.info("GenerateProposalDAO.findByProposalNumberIsNotNullAndSourceSystemNotAndLeadIdIn(), leadIds = " + leadIds);

		return repository.findByProposalNumberIsNotNullAndSourceSystemNotAndLeadIdIn("STAR_RENEWAL", leadIds);
	}
	
	public List<GenerateProposalEntity> findBySourceSystemAndLeadIdIn(List<String> leadIds) {

		logger.info("GenerateProposalDAO.findBySourceSystemAndLeadIdIn(), leadIds = " + leadIds );

		return repository.findBySourceSystemAndLeadIdIn("STAR_RENEWAL", leadIds);
	}

	public List<GenerateProposalEntity> findByUpdateDateBetweenAndSourceSystem(Date fromDate, Date toDate) {

		logger.info("GenerateProposalEntity.findByUpdateDateBetween(), fromDate = " + fromDate + ", toDate = " + toDate);

		return repository.findByUpdateDateBetweenAndSourceSystem(fromDate, toDate, "STAR_RENEWAL");
	}
}
