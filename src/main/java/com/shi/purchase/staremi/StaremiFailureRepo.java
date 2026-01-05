package com.shi.purchase.staremi;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StaremiFailureRepo extends JpaRepository<StaremiFailure, Long> {
	
	@Query(nativeQuery = true, value = "SELECT * FROM installment_failure WHERE request_date >=:startDate AND request_date <:endDate")
	List<StaremiFailure> findByBetweenDates(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

}
