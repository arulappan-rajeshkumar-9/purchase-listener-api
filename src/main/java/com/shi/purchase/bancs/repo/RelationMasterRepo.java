package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.bancs.entity.RelationShipEntity;

public interface RelationMasterRepo extends JpaRepository<RelationShipEntity, Long> {

}
