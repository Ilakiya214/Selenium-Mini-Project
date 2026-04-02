package com.orangeHRM.test;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.DBConnection;
import com.orangehrm.utilities.ExtentManager;

public class DBVerificationTest extends BaseClass {
	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod
	public void setupPages() {
		loginPage =new LoginPage(getDriver());
		homePage =new HomePage(getDriver());
	}
	
	@Test(dataProvider="emplVerification" , dataProviderClass = DataProvider.class)
	public void verifyEmployeeNameFromDB(String emplID,String empName) {
		
		SoftAssert softAssert = getSoftAssert();
		
		ExtentManager.logStep("Logging with Admin Credentials");
		loginPage.login(prop.getProperty("username"), prop.getProperty("password"));
		
		ExtentManager.logStep("Click on PIM tab");
		homePage.clickOnPIMTab();
		
		ExtentManager.logStep("Search for employee");
		homePage.employeeSearch(empName);
		
		ExtentManager.logStep("Get the employee name from the database");
		String employee_id=emplID;
		
		//Fetch the data into a map
		
		Map<String, String>employeeDetails =DBConnection.getEmployeeDetails(employee_id);
		
		String emplFirstName= employeeDetails.get("firstName");
		String emplMiddleName=employeeDetails.get("middleName");
		String emplLastName=employeeDetails.get("lastName");
		
		String emplFirstAndMiddleName =(emplFirstName+" "+emplMiddleName).trim();
		
		ExtentManager.logStep("Verify the employee first and middle name");
		softAssert.assertTrue(homePage.verifyEmployeeFirstAndMiddleName(emplFirstAndMiddleName),"First and Middle name are not matching: ");
		
		ExtentManager.logStep("Verify the employee last name");
		softAssert.assertTrue(homePage.verifyEmployeeLastName(emplLastName));
		
		ExtentManager.logStep("DB Validation Completed");
		
		softAssert.assertAll();
		
		
		
	}
	

}
