//package com.shi.purchase.bancs.util;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//
//import net.sf.jasperreports.components.table.StandardColumn;
//import net.sf.jasperreports.engine.DefaultJasperReportsContext;
//import net.sf.jasperreports.engine.JRException;
//import net.sf.jasperreports.engine.JasperCompileManager;
//import net.sf.jasperreports.engine.JasperExportManager;
//import net.sf.jasperreports.engine.JasperFillManager;
//import net.sf.jasperreports.engine.JasperPrint;
//import net.sf.jasperreports.engine.JasperReport;
//import net.sf.jasperreports.engine.JasperReportsContext;
//import net.sf.jasperreports.engine.SimpleJasperReportsContext;
//import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
//import net.sf.jasperreports.engine.design.JRDesignBand;
//import net.sf.jasperreports.engine.design.JRDesignComponentElement;
//import net.sf.jasperreports.engine.design.JRDesignExpression;
//import net.sf.jasperreports.engine.design.JRDesignSection;
//import net.sf.jasperreports.engine.design.JRDesignTextField;
//import net.sf.jasperreports.engine.design.JasperDesign;
//import net.sf.jasperreports.extensions.DefaultExtensionsRegistry;
//import net.sf.jasperreports.extensions.ExtensionsRegistry;
//
//
//	
//	// Sample data class
//	class MyData {
//	    private String name;
//	    private int age;
//	 
//	    // Constructor, Getters, and Setters
//	    public MyData(String name, int age) {
//	this.name = name;
//	        this.age = age;
//	    }
//	    public String getName() { return name; }
//	    public int getAge() { return age; }
//	}
//	 
//	public class JasperTableExample {
//	 
//	    public static void main(String[] args) throws JRException {
//	        // Register the TableComponent in the library
//	        JasperReportsContext jasperReportsContext = DefaultJasperReportsContext.getInstance();
//	       // ComponentExtensionsRegistryFactory.setExtensionsRegistry(jasperReportsContext);
//	        
//	    	  ExtensionsRegistry extesions=new DefaultExtensionsRegistry();
//	    	  jasperReportsContext=new SimpleJasperReportsContext();
//	    	  jasperReportsContext.set
//	    	  
//	    	
//	        // 1. Initialize the JasperDesign
//	        JasperDesign jasperDesign = new JasperDesign();
//	        jasperDesign.setName("tableReport");
//	        jasperDesign.setPageWidth(595);
//	        jasperDesign.setPageHeight(842);
//	        jasperDesign.setColumnWidth(555);
//	 
//	        // 2. Create a Table Component Element
//	        JRDesignComponentElement tableElement = new JRDesignComponentElement();
//	        tableElement.setX(0);
//	        tableElement.setY(0);
//	        tableElement.setWidth(555);
//	        tableElement.setHeight(200);  // set height as needed
//	        
//	        // 3. Initialize the Table Component with JRDesignTable
//	        JRDesignTable table = new JRDesignTable();
//	 
//	        // 4. Define the Table Columns and Headers
//	        // Name Column
//	        StandardColumn nameColumn = new StandardColumn();
//	        nameColumn.setWidth(200); // set column width
//	        JRDesignTextField nameHeaderField = new JRDesignTextField();
//	        nameHeaderField.setExpression(new JRDesignExpression("\"Name\""));
//	        nameColumn.setColumnHeader(nameHeaderField);
//	 
//	        // Name Field in Detail Row
//	        JRDesignTextField nameField = new JRDesignTextField();
//	        nameField.setExpression(new JRDesignExpression("$F{name}"));
//	        nameColumn.setDetailCell(nameField);
//	 
//	        // Age Column
//	        StandardColumn ageColumn = new StandardColumn();
//	        ageColumn.setWidth(200); // set column width
//	        JRDesignTextField ageHeaderField = new JRDesignTextField();
//	        ageHeaderField.setExpression(new JRDesignExpression("\"Age\""));
//	        ageColumn.setColumnHeader(ageHeaderField);
//	 
//	        // Age Field in Detail Row
//	        JRDesignTextField ageField = new JRDesignTextField();
//	        ageField.setExpression(new JRDesignExpression("$F{age}"));
//	        ageColumn.setDetailCell(ageField);
//	 
//	        // Add columns to the table
//	        table.addColumn(nameColumn);
//	        table.addColumn(ageColumn);
//	 
//	        // 5. Set the JRDesignTable to the JRDesignComponentElement
//	        tableElement.setComponent(table);
//	 
//	        // 6. Add the table element to the JasperDesign
//	        JRDesignBand detailBand = new JRDesignBand();
//	        detailBand.setHeight(200); // set height to contain the table
//	        detailBand.addElement(tableElement);
//	        
//	        // Add the detail band to the JasperDesign
//	        JRDesignSection detailSection = (JRDesignSection) jasperDesign.getDetailSection();
//	        detailSection.addBand(detailBand);
//	 
//	        // 7. Compile the JasperReport
//	        JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
//	 
//	        // 8. Prepare data source
//	        List<MyData> data = Arrays.asList(
//	            new MyData("Alice", 30),
//	            new MyData("Bob", 45),
//	            new MyData("Charlie", 25)
//	        );
//	        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
//	 
//	        // 9. Fill the report
//	        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), dataSource);
//	 
//	        // 10. Export the report (to PDF for example)
//	        JasperExportManager.exportReportToPdfFile(jasperPrint, "tableReport.pdf");
//	    }
//	}
//
//	
//	
//
