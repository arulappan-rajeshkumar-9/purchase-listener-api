package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.ProductSchemeMaster;

public interface ProductScenarioMasterRepo extends JpaRepository<ProductSchemeMaster, Long> {
	
	public ProductSchemeMaster findAllBysourceSchemeDescAndStatusAndProduct(String scheme,int status,String productCode);

}
