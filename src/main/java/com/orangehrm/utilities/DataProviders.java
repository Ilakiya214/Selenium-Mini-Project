package com.orangehrm.utilities;

import java.io.IOException;
import java.util.List;

import org.testng.annotations.DataProvider;

public class DataProviders {
	private static final String FILE_PATH = System.getProperty("user.dir")+"/src/test/resources/testdata/TestData.xlsx";
	
	@DataProvider(name="validLoginData")
	public static Object[][] validLoginData() throws IOException{
		return getSheetData("validLoginData");
	}
	
	@DataProvider(name="invalidLoginData")
	public static Object[][] invalidLoginData() throws IOException{
		return getSheetData("invalidLoginData");
	}
	
	@DataProvider(name="emplVerification")
	public static Object[][] emplVerification() throws IOException{
		return getSheetData("emplVerification");
	}
	
	private static Object[][] getSheetData(String sheetName) throws IOException{
		List<String[]> sheetData =ExcelReaderUtility.getSheetData(FILE_PATH, sheetName);
		
		Object[][] data = new Object[sheetData.size()][sheetData.get(0).length];
		
		for(int i=0;i<sheetData.size();i++)
		{
			data[i] = sheetData.get(i);
		}
		
		return data;
	}

}
