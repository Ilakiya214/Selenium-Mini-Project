package com.orangeHRM.test;

import org.testng.SkipException;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;

public class DummyClass extends BaseClass{
	
	@Test
	
	public void dummyTest()
	{
		//ExtentManager.startTest("Dummy Test 1t"); -->This has been implemented in TestListener
		String title = getDriver().getTitle();
		ExtentManager.logStep("verifying the title");
		assert title.equals("OrangeHRM"): "Test Failed - Title is not matching";
		
		System.out.println("Test passed-Title is matching");
		ExtentManager.logSkip("This case is skipped");
		throw new  SkipException("Skipping the test as part of Testing");
	}

}
