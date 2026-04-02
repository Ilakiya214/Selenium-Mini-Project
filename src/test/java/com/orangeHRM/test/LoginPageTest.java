package com.orangeHRM.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.ExtentManager;

public class LoginPageTest extends BaseClass{
	
	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod
	public void setupPages() {
		loginPage =new LoginPage(getDriver());
		homePage =new HomePage(getDriver());
	}
	
	@Test(dataProvider="validLoginData" , dataProviderClass = DataProvider.class)
	public void verifyValidLoginTest(String username, String password) {
		//ExtentManager.startTest("Valid login Test");  -->This has been implemented in TestListener
		System.out.println("Running testMethod1 on thread: "+ Thread.currentThread().getId());
		ExtentManager.logStep("Navigating to Login page by entering username and password");
		loginPage.login(username, password);
		ExtentManager.logStep("Verifying Admin tab is visible otr not");
		Assert.assertTrue(homePage.isAdminTabVisible(),"Admin Tab should be visible after successful login");
		ExtentManager.logStep("Validation successfull");
		homePage.logout();
		ExtentManager.logStep("Logged out Successfully");
		staticWait(2);
		
	}
	
	@Test(dataProvider="invalidLoginData" , dataProviderClass = DataProvider.class)
	public void invalidLoginTest(String username,String password) {
		//ExtentManager.startTest(" In-valid login Test");  -->This has been implemented in TestListener
		System.out.println("Running testMethod2 on thread: "+ Thread.currentThread().getId());
		loginPage.login(username, password);
		ExtentManager.logStep("Navigating to Login page by entering username and password");
		String expectederrorMessage="Invalid Credentials";
		ExtentManager.logStep("Validation  successfull");
		ExtentManager.logStep("Logged out Successfully");
		Assert.assertTrue(loginPage.verifyErrorMessage(expectederrorMessage), "Test Failed: Invalid Error Message");
	}
	
	

}
