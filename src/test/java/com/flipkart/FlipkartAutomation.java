package com.flipkart;

//Import required Java and Selenium classes
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.google.common.io.Files;

public class FlipkartAutomation {
	
	//Declare WebDriver instance to control the browser
	WebDriver driver;
	
	//This method executes before each test case
	@BeforeMethod
	public void setUp()
	{
		//Launch Chrome browser
		driver=new ChromeDriver();
		
		//Open Flipkart website
		driver.get("https://www.flipkart.com/");
		
        //Maximize the browser window
		driver.manage().window().maximize();
		
		try
		{
			//Attempt to close the initial login popup if it is displayed
			driver.findElement(By.xpath("//span[@role='button']")).click();
		}
		catch(Exception e)
		{
			//Ignore the exception if the popup is not present and continue execution
		}
	}
	
	//Test method that automates Flipkart end-to-end flow
	@Test(description="Automates Flipkart product search, filter, add to cart, and negative login validation")
	public void flipkartTest() throws IOException, InterruptedException
	{
		//Locate the search input field
		WebElement searchField=driver.findElement(By.xpath("//input[contains(@placeholder,'Search for Products')]"));
		
		//Enter product name into search field
		searchField.sendKeys("iPhone");
		
		//Submit the search
		searchField.submit();
		
		//Apply REDMI brand filter
		driver.findElement(By.xpath("//div[text()='REDMI']/preceding-sibling::div")).click();
		
		//Wait for filter results to load
		Thread.sleep(3000);
		
		//Click on a product from the search results
		driver.findElement(By.xpath("(//div[@class='lvJbLV col-12-12'])[3]/descendant::div/descendant::a")).click();

		//Capture all open browser window IDs
		Set<String> windowIds=driver.getWindowHandles();
		
		//Switch control to the newly opened product window
		for(String window:windowIds)
		{
			driver.switchTo().window(window);
			
			//Verify correct product page using page title
			if(driver.getTitle().equals("REDMI Note 10 Pro Max (128 GB Storage, 6 GB RAM) Online at Best Price On Flipkart.com"))
			{
				break;
			}
		}
		
		//Take screenshot of the product page
		TakesScreenshot ts=(TakesScreenshot) driver;
		File srcFile=ts.getScreenshotAs(OutputType.FILE);
		File dectFile=new File("D:\\FLMworkspace\\FlipkartAutomation\\screenshots\\ProductDetails.png");
		Files.copy(srcFile, dectFile);
		
		//Print product name in console
		System.out.println("product name - "+driver.findElement(By.xpath("//span[@class='LMizgS']")).getText());
		
		//Print product price in console
		System.out.println("product price - "+driver.findElement(By.xpath("//div[@class='hZ3P6w bnqy13']")).getText());
		
		//Click on Add to Cart button
		driver.findElement(By.xpath("//li[@class='col col-6-12 ']/child::button")).click();
		
		//Refresh and navigate to validate cart count
		driver.navigate().refresh();
		driver.navigate().back();
		driver.navigate().refresh();
		
		//Explicit wait until cart count is visible
		WebDriverWait myWait=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='l9GIs9']")));
	
		//validate that cart count is "1"
		Assert.assertEquals(driver.findElement(By.xpath("//div[@class='l9GIs9']")).getText(),"1");
		
		//Navigate forward to cart page
		driver.navigate().forward();
		
		//Wait until Place Order button is visible
		WebDriverWait myWait2=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait2.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='L0Haov r3CJ9p']/descendant::button")));
		
		//Click on Place Order button
		driver.findElement(By.xpath("//div[@class='L0Haov r3CJ9p']/descendant::button")).click();
		
		//Wait until mobile number input field is visible
		WebDriverWait myWait3=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait3.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='XizdcU NjsWx9']/child::input")));
		
		//Enter invalid mobile number
		driver.findElement(By.xpath("//div[@class='XizdcU NjsWx9']/child::input")).sendKeys("9999999999");
		
		//Click on continue button
		driver.findElement(By.xpath("//button[@type='submit']")).click();
		
		//Wait until error message is displayed
		WebDriverWait myWait4=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait4.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='LERBMj']")));
		
		//validate error message text
		Assert.assertEquals(driver.findElement(By.xpath("//div[@class='LERBMj']")).getText(),"Something's not right. Please try again.");
		
		/*
		 * Further steps require OTP authentication, which cannot be automated.
		 * Hence, navigation to the payment options page and payment selection
		 * (Cash on Delivery / UPI / Credit or Debit Card) are not included.
		 */
	}
	
	//This method executes after each test case
	@AfterMethod
	public void tearDown()
	{
		try {
			
			//Pause execution to observe final result
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		//Close browser and terminate WebDriver session
		driver.quit();
	}

}
