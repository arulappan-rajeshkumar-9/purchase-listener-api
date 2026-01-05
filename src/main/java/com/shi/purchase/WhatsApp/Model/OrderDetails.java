
package com.shi.purchase.WhatsApp.Model;

import java.util.List;

import lombok.Data;

@Data
public class OrderDetails {

    public String currency;
    public Order order;
    public List<PaymentSetting> payment_settings;
    public String reference_id;
    public TotalAmount total_amount;
    public String type;

}
