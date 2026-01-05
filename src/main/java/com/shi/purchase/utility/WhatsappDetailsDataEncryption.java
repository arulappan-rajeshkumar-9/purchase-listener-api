package com.shi.purchase.utility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.model.entity.WhatsappAndEmailDetails;
import com.shi.purchase.repo.WhatsappAndEmailDetailsRepo;

@Service
public class WhatsappDetailsDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(ProposalHistoryDataEncryption.class);

	@Autowired
	WhatsappAndEmailDetailsRepo whatsapprepo;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<WhatsappAndEmailDetails> leadIdList = whatsapprepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"WhatsappRequestDetails.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {

				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					paymentLogTTB.setDescription("SUCCESS");
				})).get();
			} else {

				logger.error("WhatsappRequestDetails.doEncryptionOrDecryption(), data size :{}", leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"WhatsappRequestDetails.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			whatsapprepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

}
