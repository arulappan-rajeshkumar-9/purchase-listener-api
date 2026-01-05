
package com.shi.purchase.WhatsApp.StatusUpdateModel;

import java.util.List;

import lombok.Data;

@Data
public class Template {

    public String name;
    public Language language;
    public List<Component> components;

}
