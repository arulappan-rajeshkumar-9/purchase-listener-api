package com.shi.purchase.bancs.util;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

public class NameDeserializer extends JsonDeserializer<String> {
    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        // Extract the first name from the object
      //  JsonNode node = p.getCodec().readTree(p);
        System.out.println("comint hfererer***");
    	
    	return p.readValueAsTree().toString();
    }
}