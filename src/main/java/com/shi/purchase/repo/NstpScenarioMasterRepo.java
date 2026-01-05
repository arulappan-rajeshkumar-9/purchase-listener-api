package com.shi.purchase.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shi.purchase.model.entity.NstpScenarioMaster;

public interface NstpScenarioMasterRepo extends JpaRepository<NstpScenarioMaster, Long> {
	// @Query(nativeQuery =true,value = "SELECT * FROM nstp_scenario_master as e
	// WHERE e.scenario_desc like %:scenarioDesc% and e.status=0 order by 1 desc ")
	List<NstpScenarioMaster> findAllByscenarioDescLike(String scenarioDesc);

	@Query(nativeQuery = true, value = "SELECT * FROM nstp_scenario_master WHERE scenario_desc like %:scenarioDesc% and status=0 and ped_loading='Y' order by 1 desc")
	List<NstpScenarioMaster> findAllByscenarioDesc(@Param("scenarioDesc")String scenarioDesc);

}
