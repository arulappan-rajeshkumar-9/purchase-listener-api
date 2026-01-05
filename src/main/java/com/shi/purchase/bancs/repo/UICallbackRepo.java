package com.shi.purchase.bancs.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.bancs.entity.UICallBackEntity;

public interface UICallbackRepo extends JpaRepository<UICallBackEntity, Long> {

}
