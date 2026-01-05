
package com.shi.purchase.model;

import lombok.Data;

@Data
public class WhatsAppLeadRequestPayload {

    public String name;
    public String mobile;
    public String pincode;
    public String email;
    public String policyPortType;
    public Object agentId;
    public Object externalagentId;
    public String type;
    public String utmSource;
    public String utmCampaign;
    public String utmTerm;
    public String utmParams;
    public Object deviceData;
    public String planCode;
    public Object agentMobile;
    public Object uId;
    public Object exAgentLead;
    public String leadSource;
    public PrefillAnswers prefillAnswers;
    public String skipTo;

}
