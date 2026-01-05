package com.shi.purchase.bancs.getpolicydetails.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolicyPaymentInformation{
    public String collectionMode;
    public String subCode;
    public String collectionType;
    public String collectionSource;
    public String collectionAmount;
    public String transactionId;
    public String transactionDate;
    public String collectionDate;
    public Object chequeNumber;
    public Object chequeStatus;
    public Object chequeRealisationDate;
    public String receiptNumber;
    public String receiptGenerationDate;
}
