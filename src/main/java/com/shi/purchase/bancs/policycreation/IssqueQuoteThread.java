/*
 * package com.shi.purchase.bancs.policycreation;
 * 
 * import java.util.concurrent.Callable; import
 * java.util.concurrent.ExecutorService; import java.util.concurrent.Executors;
 * import java.util.concurrent.FutureTask; import
 * java.util.concurrent.ScheduledExecutorService; import
 * java.util.concurrent.TimeUnit;
 * 
 * import com.shi.purchase.bancs.IssueQuote.IssueQuoteService;
 * 
 * public class IssqueQuoteThread implements Callable<String> { String leadId;
 * IssueQuoteService policyIssueQuote;
 * 
 * public IssqueQuoteThread(String leadId, IssueQuoteService policyIssueQuote) {
 * this.leadId = leadId; this.policyIssueQuote = policyIssueQuote; }
 * 
 * @Override public String call() throws Exception {
 * policyIssueQuote.getPloicyIssueQuoteData(leadId); return null; }
 * 
 * public static void doIssueQuote(FutureTask<String> futureTask1) {
 * ExecutorService executor = Executors.newFixedThreadPool(30);
 * executor.submit(futureTask1); ScheduledExecutorService cancelExecutor =
 * Executors.newSingleThreadScheduledExecutor(); cancelExecutor.schedule(() ->
 * futureTask1.cancel(true), 180, TimeUnit.SECONDS); }
 * 
 * }
 */