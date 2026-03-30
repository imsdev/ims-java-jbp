package com.ibm.jbp.lab;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import com.ibm.ims.dli.tm.Application;
import com.ibm.ims.dli.tm.ApplicationFactory;
import com.ibm.ims.dli.tm.Transaction;
import com.ibm.ims.jdbc.IMSDataSource;

public class JBPLAB{
	public static void main(String[] args) {
		
		try {
			executeNativeApplication();
			
		} catch (Exception e) {
			System.out.println("Abnormal error occurred: " + e.getMessage());
			e.printStackTrace();
		}
	}
	private static Connection createAnImsConnection(int driverType) throws Exception{
		Connection connection = null;
		
		if (driverType == 4) {
			
			IMSDataSource ds = new IMSDataSource();
			ds.setHost("sample.host.name");
			ds.setPortNumber(5555);
			ds.setDriverType(driverType);
			ds.setUser("myUser");
			ds.setPassword("myPass");
			ds.setDatabaseName("xml://JBPLAB");
			connection = ds.getConnection();
			
		} else if (driverType == 2) {
			// Establish a Type 2 Connection Here. 
			
		} else {
			throw new Exception("Invalid driver type specified: " + driverType);
		}
		
		
		return connection;
	}
	
	private static void executeNativeApplication() throws Exception {
		// Exercise - Write a native IMS JBP application
		// Create a Connection Object using a type 2 connection
		
		// Start the unit of work
		Application app = ApplicationFactory.createApplication();
        Transaction transaction = app.getTransaction();
        
		// Do some work by displaying your inserted record
		String sql = "REPLACE WITH YOUR QUERY";
		
		Statement st = connection.createStatement();
		ResultSet rs = st.executeQuery(sql);
		ResultSetMetaData rsmd = rs.getMetaData();
		int colCount = rsmd.getColumnCount();
		
		// Display your results
		
		
		connection.close();	
		app.end();
	}
}
