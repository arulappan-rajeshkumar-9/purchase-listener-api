
package com.shi.purchase.WhatsApp.Model;

import java.util.List;

import lombok.Data;

@Data
public class Component {
    public String type;
    public List<Parameter> parameters;
    public String sub_type;
    public Integer index;
}
