package com.shi.purchase.staremi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InstallmentReceiptRepo extends JpaRepository<InstallmentReceipt, Long> {

	List<InstallmentReceipt> findAllByerrDescLike(String errDesc);

	@Query(nativeQuery = true, value = "SELECT * FROM installment_receipt WHERE err_desc like %:errDesc% and status=0 and retry='Y' order by 1 desc")
	List<InstallmentReceipt> findAllByerrDesc(String errDesc);

}
