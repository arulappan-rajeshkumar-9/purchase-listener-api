
package com.shi.purchase.WhatsApp.StatusUpdateModel;

import lombok.Data;

@Data
public class PaymentStatusUpdateReq {

    public String messaging_product;
    public String recipient_type;
    public String to;
    public String type;
    public Template template;
    public Metadata metadata;

}
