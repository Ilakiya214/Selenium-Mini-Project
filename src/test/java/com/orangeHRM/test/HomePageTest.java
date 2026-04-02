package com.orangeHRM.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.ExtentManager;

public class HomePageTest extends BaseClass {

	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod
	public void setupPages() {
		loginPage =new LoginPage(getDriver());
		homePage =new HomePage(getDriver());
	}
	
	@Test(dataProvider="invalidLoginData" , dataProviderClass = DataProvider.class)
	public void verifyOrangeHRMLogo(String username, String password) {
		//ExtentManager.startTest("Home page logo Test"); -->This has been implemented in TestListener
		ExtentManager.logStep("Navigating to Login page by entering username and password");
		loginPage.login(username, password);
		ExtentManager.logStep("Verifying Logo is visible otr not");
		Assert.assertTrue(homePage.verifyOrangeHRMlogo(),"Logo is not visible");
		ExtentManager.logStep("Validation successfull");
		ExtentManager.logStep("Logged out Successfully");

	}
}
