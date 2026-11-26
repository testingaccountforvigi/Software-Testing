package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/** Login page from the supplied starter framework, enhanced with explicit waits. */
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtUsername = By.name("username");
    private final By txtPassword = By.name("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
    }

    public void loginAsAdmin() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername)).clear();
        driver.findElement(txtUsername).sendKeys(ConfigReader.getUsername());
        driver.findElement(txtPassword).clear();
        driver.findElement(txtPassword).sendKeys(ConfigReader.getPassword());
        wait.until(ExpectedConditions.elementToBeClickable(btnLogin)).click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/dashboard"),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[normalize-space()='Dashboard']"))
        ));
    }
}
