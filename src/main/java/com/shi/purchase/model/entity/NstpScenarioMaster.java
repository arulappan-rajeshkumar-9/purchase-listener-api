package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "nstp_scenario_master")
public class NstpScenarioMaster {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scenarioId;
	
	private String scenarioDesc;
	private int status;
	private String pedLoading;

	@Column(name="createdDate",columnDefinition ="DATETIME")
    private Date createdDate;
  
    @Column(name="modifiedDate",columnDefinition ="DATETIME")
    private Date  modifiedDate;
	
}
