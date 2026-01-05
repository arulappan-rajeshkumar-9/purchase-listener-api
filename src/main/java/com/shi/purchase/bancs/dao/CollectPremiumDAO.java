package com.shi.purchase.bancs.dao;

import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;

@Transactional
@Repository
public class CollectPremiumDAO extends ShiAbstractDAO<CollectPremiumEntity>{

	private static final Logger logger = LoggerFactory.getLogger(CollectPremiumDAO.class);
	
	@Autowired
	private CollectPremiunRepo	repository;
	
	public CollectPremiumDAO( CollectPremiunRepo repository ) {

		super( repository );
		this.repository = repository;
	}
	
	public List<CollectPremiumEntity> findByLeadIdIn(List<String> leadIds) {

		logger.info("CollectPremiumDAO.findByLeadIdIn(), leadIds = " + leadIds);

		return repository.findByLeadIdIn(leadIds);
	}
	
	public List<CollectPremiumEntity> findByUpdateDateBetween(Date fromDate, Date toDate) {

		logger.info("CollectPremiumDAO.findByUpdateDateBetween(), fromDate = " + fromDate + ", toDate = " + toDate);

		return repository.findByUpdateDateBetween(fromDate, toDate);
	}

}
