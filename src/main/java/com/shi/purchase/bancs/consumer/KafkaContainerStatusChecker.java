//package com.shi.purchase.bancs.consumer;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import org.apache.commons.lang.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
//import org.springframework.kafka.listener.MessageListenerContainer;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import com.shi.purchase.bancs.util.ProposalUtil;
//
//@Component
//public class KafkaContainerStatusChecker {
//	@Autowired
//	private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;
//	@Autowired
//	ProposalUtil proposalutil;
//	private static final Logger logger = LoggerFactory.getLogger(KafkaContainerStatusChecker.class);
//
//	@Scheduled(fixedRate = 20000) // Check every 20 seconds
//	public void checkKafkaListenerContainers() {
//		String imagetypesconfig = proposalutil.getCommonMessage("KafaTopics", null);
//		List<String> groupList = new ArrayList<>();
//		if (StringUtils.isEmpty(imagetypesconfig)) {
//			groupList.add("bancscreate-proposal-group");
//			groupList.add("createProposal-withIssqueQuoteGroup");
//			groupList.add("bancs-issuepolicy-group");
//			groupList.add("bancs-issueQuote-group");
//			groupList.add("proposalFirst-Paymet-Flow-Group");
//			groupList.add("Paymet-First-Flow-Group");
//			groupList.add("proposal-With-Payment");
//		} else {
//			groupList=Arrays.asList(imagetypesconfig.split(","));
//		}
//
//		for (MessageListenerContainer container : kafkaListenerEndpointRegistry.getListenerContainers()) {
//			String containergroupdID = container.getGroupId();
//			//logger.info("container id is *****: " + containergroupdID);
//			if (groupList.contains(containergroupdID)) {
//				if (container != null && !container.isRunning()) {
//					// String listenerId = container.getListenerId();
//					logger.info("Kafka listener container is stopped for listener ID: " + containergroupdID);
//					container.start();
//				}
//			}
//		}
//	}
//}
