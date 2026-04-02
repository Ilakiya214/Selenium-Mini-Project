package com.orangehrm.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;
import org.apache.logging.log4j.Logger;


public class BaseClass {

	protected static Properties prop;
	//protected static WebDriver driver;
	//private static ActionDriver actionDriver;
	public static final Logger logger = LoggerManager.getLogger(BaseClass.class);
	
	private static ThreadLocal<WebDriver> driver  =new ThreadLocal<>();
	private static ThreadLocal<ActionDriver> actionDriver  =new ThreadLocal<>();
	
	protected ThreadLocal<SoftAssert> softAssert = ThreadLocal.withInitial(SoftAssert :: new );
	
	//Getter method for soft assert
	public SoftAssert getSoftAssert() {
		return softAssert.get();
		
	}
	
	@BeforeSuite
	// Load configuration file
	
	public void loadconfig() throws IOException {

		prop = new Properties();
		FileInputStream fis = new FileInputStream(System.getProperty("user.dir") + "src/main/resources/config.properties");
		prop.load(fis);
		logger.info("config.properties file loaded");
		
		//Start the extent Report
		//ExtentManager.getReporter(); ---> This has been implemented in TestListener

	}
	
	@BeforeMethod

	// synchronized is declared to make sure only one thread can use the method at a time even though we run the script in parallel mode
	public synchronized void setup() throws IOException {
		
		System.out.println("Setting up WebDriver for:"+this.getClass().getSimpleName());
		launchBrowser();
		configureBrowser();
		staticWait(2);
		logger.info("WebDriver initialized and Browser Maximised");
		logger.trace("This is a Trace Message");
		logger.error("This is a Error Message");
		logger.debug("This is a Debug Message");
		logger.fatal("This is a Fatal Message");
		logger.warn("This is a Warn Message");


		

		/*// Initialize the action Driver only once 
		if(actionDriver == null) {
			actionDriver = new ActionDriver(driver);
			//System.out.println("ActionDriver Instance is created");
			logger.info("ActionDriver Instance is created" +Thread.currentThread().getId());
			
		} */
	
		//Initialize ActionDriver for the current thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("ActionDriver initialized for thread:"+Thread.currentThread().getId());
	}

	// Initialize the WebDriver based on browser defined in config.properties file

	private synchronized void  launchBrowser() {
	
		String browser = prop.getProperty("browser");

		if (browser.equalsIgnoreCase("chrome")) {
			

			// Create ChromeOptions
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--headless"); // Run Chrome in headless mode
			options.addArguments("--disable-gpu"); // Disable GPU for headless mode
			//options.addArguments("--window-size=1920,1080"); // Set window size
			options.addArguments("--disable-notifications"); // Disable browser notifications
			options.addArguments("--no-sandbox"); // Required for some CI environments like Jenkins
			options.addArguments("--disable-dev-shm-usage"); // Resolve issues in resource-limited environments

			//driver = new ChromeDriver();
			driver.set(new ChromeDriver());      //New changes as per the thread
			ExtentManager.registerDriver(getDriver());
		}

		else if (browser.equalsIgnoreCase("firefox")) {
			// Create FirefoxOptions
			FirefoxOptions options = new FirefoxOptions();
			options.addArguments("--headless"); // Run Firefox in headless mode
			options.addArguments("--disable-gpu"); // Disable GPU rendering (useful for headless mode)
			options.addArguments("--width=1920"); // Set browser width
			options.addArguments("--height=1080"); // Set browser height
			options.addArguments("--disable-notifications"); // Disable browser notifications
			options.addArguments("--no-sandbox"); // Needed for CI/CD environments
			options.addArguments("--disable-dev-shm-usage"); // Prevent crashes in low-resource environments

			
			//driver = new FirefoxDriver();
			driver.set(new FirefoxDriver());     //New changes as per the thread
			ExtentManager.registerDriver(getDriver());
			
		} else if (browser.equalsIgnoreCase("edge")) {
			
			//Edge options
			EdgeOptions options = new EdgeOptions();
			options.addArguments("--headless"); // Run Edge in headless mode
			options.addArguments("--disable-gpu"); // Disable GPU acceleration
			options.addArguments("--window-size=1920,1080"); // Set window size
			options.addArguments("--disable-notifications"); // Disable pop-up notifications
			options.addArguments("--no-sandbox"); // Needed for CI/CD
			options.addArguments("--disable-dev-shm-usage"); // Prevent resource-limited crashes
			//driver = new EdgeDriver();
			driver.set(new EdgeDriver());         //New changes as per the thread
			ExtentManager.registerDriver(getDriver());
		} else {
			throw new IllegalArgumentException("Browser Not Supported:" + browser);
		}

	}
	
	// Configure browser settings such as implicit wait, maximize browser, navigate to the URL
	private void configureBrowser()
	{
		// Implicit wait
		int implicitwait = Integer.parseInt(prop.getProperty("implicitWait"));
		getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitwait));

		// maximize the browser
		driver.get().manage().window().maximize();

		// navigate to browser
		try {
			getDriver().get(prop.getProperty("url"));
		} catch (Exception e) {
			System.out.println("Failed to navigate to the URL:"+e.getMessage());
		}
	}

	
	@AfterMethod

	public synchronized void tearDown() {
		if (getDriver() != null) {
			try {
				getDriver().quit();
			} catch (Exception e) {
				System.out.println("Unable to quit the driver:"+e.getMessage());
			}
		}
		logger.info("WebDriver instance is closed");
		driver.remove();
		actionDriver.remove();
		//driver=null;
		//actionDriver=null;
		//ExtentManager.endTest(); -->> This has been implemented in TestListener
	}
	
/*	
	//Getter method for prop
	public static Properties getProp() {
		return prop;
	}

	//Driver getter method 
	public WebDriver getDriver()
	{
		return driver;
	} */
	
	//Getter Method for WebDriver
	
	public static WebDriver getDriver() {
		if(driver.get()==null) {
			System.out.println("WebDriver is not initialized");
			throw new IllegalStateException("WebDriver is not initialized");
		}
		return driver.get();
		
	}
	
	//Getter Method for ActionDriver
	
		public static ActionDriver getActionDriver() {
			if(actionDriver.get()==null) {
				System.out.println("ActionDriver is not initialized");
				throw new IllegalStateException("ActionDriver is not initialized");
			}
			return actionDriver.get();
			
		}
		//Getter method for prop public static properties getProp(){return prop;}
		
		public static Properties getProp() {
			return prop;
		}
		
	
	//Driver setter method
	
	public void setDriver(ThreadLocal<WebDriver> driver)
	{
		this.driver=driver;
	}
	//static wait for pause

	public void staticWait(int seconds)
	{
		LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
		
	}
	
}