package com.shi.purchase.bancs.util;

import java.time.LocalDateTime;

public interface EncryptionService {

	void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads);
}
