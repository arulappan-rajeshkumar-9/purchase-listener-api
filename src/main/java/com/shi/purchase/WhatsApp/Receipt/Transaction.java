

package com.shi.purchase.WhatsApp.Receipt;

import com.shi.purchase.WhatsApp.Model.Amount;

public class Transaction {

    public String id;
    public String type;
    public String status;
    public Integer created_timestamp;
    public Integer updated_timestamp;
    public Amount amount;
    public OrderAmount order_amount;
    public String currency;
    public Method method;

}
