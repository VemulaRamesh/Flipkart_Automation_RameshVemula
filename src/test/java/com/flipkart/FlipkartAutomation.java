package com.flipkart;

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
	
	WebDriver driver;
	@BeforeMethod
	public void setUp()
	{
		
		// starts chrome browser
		driver=new ChromeDriver();
		
		//Launch flipkart website
		driver.get("https://www.flipkart.com/ ");
		
		//maximize window
		driver.manage().window().maximize();
	}
	
	@Test
	public void flipkartAutomationTest() throws IOException, InterruptedException
	{
		// search product iPhone and enter
		WebElement searchField=driver.findElement(By.xpath("//input[@placeholder='Search for Products, Brands and More']"));
		searchField.sendKeys("iPhone");
		searchField.submit();
		
		//Add filter click on redmi checkbox
		driver.findElement(By.xpath("//div[text()='REDMI']/preceding-sibling::div")).click();
		
		//using hard wait i.e.. thread.sleep() because page taking time to load
		Thread.sleep(3000);
		
		//select product from the search results and click
		driver.findElement(By.xpath("(//div[@class='lvJbLV col-12-12'])[3]/descendant::div/descendant::a")).click();
		
		//navigate to the product details page
		Set<String> windowIds=driver.getWindowHandles();
		
		for(String windowId:windowIds)
		{
			driver.switchTo().window(windowId);
			if(driver.getTitle().equals("REDMI Note 10 Pro Max (128 GB Storage, 6 GB RAM) Online at Best Price On Flipkart.com"))
			{
				break;
			}
		}
		
		//Capture the product details
		TakesScreenshot ts=(TakesScreenshot) driver;
		File srcFile=ts.getScreenshotAs(OutputType.FILE);
		File destFile=new File("D:\\FLMworkspace\\FlipkartAutomation\\screenshots\\flipkartproduct.png");
		Files.copy(srcFile, destFile);
		
		//print the product name and product price. 
		System.out.println("Product Name - "+driver.findElement(By.xpath("//span[@class='LMizgS']")).getText());
		System.out.println("Product Price - "+driver.findElement(By.xpath("//div[@class='hZ3P6w bnqy13']")).getText());
		
		//Part 2: Cart and Checkout 
		
		//Click on add to cart
		driver.findElement(By.xpath("//li[@class='col col-6-12 ']/child::button")).click();
				
		//Verify that the product has been added to cart successfully
		WebElement productAdded=driver.findElement(By.xpath("//a[text()='REDMI Note 10 Pro Max (Glacial Blue, 128 GB)']"));
		Assert.assertEquals(productAdded.getText(),"REDMI Note 10 Pro Max (Glacial Blue, 128 GB)");
				
		//Click on place order
		//using webdriver wait for expected condition to appear
		WebDriverWait myWait1=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait1.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='L0Haov r3CJ9p']/descendant::button")));
		driver.findElement(By.xpath("//div[@class='L0Haov r3CJ9p']/descendant::button")).click();
				
		//Part 3: Login and Payment Flow
				
		//using webdriver wait for expected condition to appear
		//Enter a dummy mobile number
		WebDriverWait myWait2=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait2.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='XizdcU NjsWx9']/child::input")));
		driver.findElement(By.xpath("//div[@class='XizdcU NjsWx9']/child::input")).sendKeys("9999999999");
				
		//Click on continue
		driver.findElement(By.xpath("//button[@type='submit']")).click();
			
		//using webdriver wait for expected condition to appear
		//Verify message displayed as"Something's not right. Please try again."
		WebDriverWait myWait3=new WebDriverWait(driver,Duration.ofSeconds(30));
		myWait3.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//div[@class='LERBMj']")));
		Assert.assertEquals(driver.findElement(By.xpath("//div[@class='LERBMj']")).getText(),"Something's not right. Please try again.");
				
		/* 
		Asking to enter OTP, so we can't perform below steps.
		13. Navigate to the payment options page. OTP automation is not required.
		14. Select any one payment method such as Cash on Delivery, UPI, or Credit/Debit Card.
		15. Validate that the selected payment option is displayed correctly.
		*/

		
	}
	
	@AfterMethod
	public void tearDown()
	{
		try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		driver.quit();
	}
}
