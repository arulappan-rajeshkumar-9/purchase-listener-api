//package com.shi.purchase.repo;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.shi.purchase.WhatsApp.Model.WhatsAppQuoteDetails;
//
//public interface WhatsAppQuoteDetailsRepo extends JpaRepository<WhatsAppQuoteDetails, Long> {
//
//	
//	@Query(nativeQuery = true, value = "select * from whatsapp_quote_details where lead_id=?1 ")
//	WhatsAppQuoteDetails getDetailsbyLeadId(String leadid);
//	
//	@Query(nativeQuery = true, value = "select * from whatsapp_quote_details where quote_id=?1 ")
//	WhatsAppQuoteDetails getDetailsbyquoteId(String quoteid);
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_quote_details SET response_payload = :response_payload, response_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateQuoteResponse(@Param("reqid") Long reqid, @Param("response_payload") String response_payload);
//	
//}
