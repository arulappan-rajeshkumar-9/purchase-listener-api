
package com.shi.purchase.WhatsApp.Receipt;

import java.util.List;

import com.shi.purchase.WhatsApp.Model.Amount;

import lombok.Data;

@Data
public class Payment {

    public String reference_id;
    public String status;
    public Amount amount;
    public String currency;
    public List<Transaction> transactions;
    public String udf1;
    public String udf2;
    public String udf3;
    public String udf4;

}
