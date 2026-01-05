/**
 * 
 */
package com.shi.purchase.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shi.purchase.model.entity.DocumentHistory;

/**
 * @author nandhini.karunanithi
 *
 */
public interface DocDetailsRepo extends JpaRepository<DocumentHistory, Long> {

}
