package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shi.purchase.model.entity.ProductNameList;


public interface ProductNameListRepo extends JpaRepository<ProductNameList, Long> {

	@Query(nativeQuery =true,value = "SELECT * FROM product_name_list where product_code=:productCode AND is_active = 'TRUE' LIMIT 1")
	ProductNameList getpaymentRecipt(String productCode);


}
