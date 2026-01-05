
package com.shi.purchase.WhatsApp.Model;

import java.util.List;

import lombok.Data;

@Data
public class Order {

    public Discount discount;
    public List<Item> items;
    public Shipping shipping;
    public String status;
    public Subtotal subtotal;
    public Tax tax;

}
