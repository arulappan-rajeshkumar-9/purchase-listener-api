package com.shi.purchase.bancs.prosalreqestDto;

import org.springframework.stereotype.Component;

@Component
public class CommonObjects {
	String isAddonProduct;
	String addonBaseProductId;

	ClientRequestRoot root;
	 
	public ClientRequestRoot getRoot() {
		return root;
	}

	public void setRoot(ClientRequestRoot root) {
		this.root = root;
	}

	

	public String getAddonBaseProductId() {
		return addonBaseProductId;
	}

	public String setAddonBaseProductId(String addonBaseProductId) {
	return	this.addonBaseProductId = addonBaseProductId;
	}

	
	
	public String getIsAddonProduct() {
		return isAddonProduct;
	}

	public String setIsAddonProduct(String isAddonProduct) {
		return this.isAddonProduct = isAddonProduct;
	}

	public String setisAddonProduct(ClientRequestRoot root) {

		isAddonProduct = root.getObjPolicyEntryETT().getAddOnProductYN();

		return setIsAddonProduct(isAddonProduct);
	}

}
