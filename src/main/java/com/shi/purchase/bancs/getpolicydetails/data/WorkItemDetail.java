package com.shi.purchase.bancs.getpolicydetails.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkItemDetail{
    public String raisedBy;
    public String raisedDate;
    public String taskType;
    public String status;
    public String remarks;
    public String completionDate;
}
