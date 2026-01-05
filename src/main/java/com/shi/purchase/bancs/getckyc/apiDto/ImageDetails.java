package com.shi.purchase.bancs.getckyc.apiDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImageDetails {
	 public String count;
	    public ArrayList<Image> images;
}
