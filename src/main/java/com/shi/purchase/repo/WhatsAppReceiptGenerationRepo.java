//package com.shi.purchase.repo;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.shi.purchase.WhatsApp.Model.WhatsAppReceiptGeneration;
//
//public interface WhatsAppReceiptGenerationRepo extends JpaRepository<WhatsAppReceiptGeneration, Long> {
//	
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET party_response_payload = :response_payload,party_id=:party_id, party_response_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updatePartyResponse(@Param("reqid") Long reqid, @Param("response_payload") String response_payload,@Param("party_id") String party_id);
//	
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET scroll_request_payload = :request_payload, scroll_request_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updatescrollRequest(@Param("reqid") Long reqid, @Param("request_payload") String response_payload);
//	
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET scroll_response_payload = :response_payload, scroll_number=:scroll_number,receipt_number=:receipt_number,scroll_response_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateScrollResponse(@Param("reqid") Long reqid, @Param("response_payload") String response_payload,@Param("scroll_number") String scroll_number,@Param("receipt_number") String receipt_number);
//	
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET lead_request_payload = :request_payload, lead_request_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateLeadRequest(@Param("reqid") Long reqid, @Param("request_payload") String request_payload);
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET lead_response_payload = :response_payload, lead_response_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateLeadResponse(@Param("reqid") Long reqid, @Param("response_payload") String response_payload);
//	
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET whatsapp_request_payload = :request_payload, whatsapp_request_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateWhatsAppRequest(@Param("reqid") Long reqid, @Param("request_payload") String request_payload);
//	
//	@Modifying
//	@Query(value = "UPDATE whatsapp_receipt_details SET whatsapp_response_payload = :response_payload, whatsapp_response_date=CURRENT_TIMESTAMP WHERE reqid = :reqid", nativeQuery = true)
//	@Transactional
//	void updateWhatsAppResponse(@Param("reqid") Long reqid, @Param("response_payload") String response_payload);
//	
//	
//
//}
