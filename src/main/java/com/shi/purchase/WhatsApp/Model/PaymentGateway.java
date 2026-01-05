
package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class PaymentGateway {

    public String type;
    public String configuration_name;
    public Payu payu;

}
