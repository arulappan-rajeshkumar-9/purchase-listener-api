
package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class Item {

    public Amount amount;
    public String name;
    public Integer quantity;
    public String retailer_id;

}
