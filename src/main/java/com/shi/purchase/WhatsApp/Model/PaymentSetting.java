package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class PaymentSetting {
    public String type;
    public PaymentGateway payment_gateway;
}
