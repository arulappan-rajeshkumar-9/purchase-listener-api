package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shi.purchase.model.entity.OfficeCodeAndDiscount;

@Repository
public interface OfficeCodeAndDiscountRepo extends JpaRepository<OfficeCodeAndDiscount, Long> {
	
	@Query(nativeQuery =true,value = "SELECT * FROM product_office_code_discount where office_code=:officeCode AND product_code=:productCode AND is_active = 'TRUE' LIMIT 1")
	OfficeCodeAndDiscount getOfficecodeDiscounts(String officeCode, String productCode);

}
