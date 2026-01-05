package com.shi.purchase.bancs.retry;

import java.lang.reflect.Field;

public class PojoToQuery {

	public static String generateInsertQuery(Object pojo) throws IllegalAccessException {
		StringBuilder query = new StringBuilder();
		Class<?> clazz = pojo.getClass();

		query.append("INSERT INTO ").append(clazz.getSimpleName()).append(" (");

		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			field.setAccessible(true);
			query.append(field.getName()).append(", ");
		}

		query.setLength(query.length() - 2); // Remove last comma and space
		query.append(") VALUES (");

		for (Field field : fields) {
			field.setAccessible(true);
			query.append("'").append(field.get(pojo)).append("', ");
		}

		query.setLength(query.length() - 2); // Remove last comma and space
		query.append(");");

		return query.toString();
	}

	public static void main(String[] args) {
		TestData datass = new TestData();
		datass.setData1("ssmmm1");
		datass.setData2("mmurga");
		datass.setLeadId("ssss");
		try {
			String Query = generateInsertQuery(datass);
			System.out.println("query &&&&7" + Query);
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

//	public String getColumName(String str) {
//
//	for
//		
//	}

}
