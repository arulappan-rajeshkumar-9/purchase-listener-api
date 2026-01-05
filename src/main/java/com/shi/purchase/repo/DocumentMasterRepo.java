/**
 * 
 */
package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.document.DocumentMaster;

/**
 * @author nandhini.karunanithi
 *
 */
public interface DocumentMasterRepo extends JpaRepository<DocumentMaster, Long> {
	public DocumentMaster findAllBydocType(String docType);

}
