package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

/** Main OrangeHRM navigation component from the supplied starter framework. */
public class NavigationBar {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public NavigationBar(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
    }

    public void openPIM() { clickMenu("PIM", "/pim/"); }
    public void openAdmin() { clickMenu("Admin", "/admin/"); }
    public void openLeave() { clickMenu("Leave", "/leave/"); }
    public void openDirectory() { clickMenu("Directory", "/directory/"); }
    public void openRecruitment() { clickMenu("Recruitment", "/recruitment/"); }
    public void openMyInfo() { clickMenu("My Info", "/pim/viewMyDetails"); }

    private void clickMenu(String menuName, String expectedPath) {
        // In OrangeHRM 5.x the clickable target is the full anchor, not the label span.
        By menuAnchor = By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//*[normalize-space()="
                + xpathLiteral(menuName) + "]]");
        By menuLabel = By.xpath("//span[normalize-space()=" + xpathLiteral(menuName) + "]");
        WebElement target;
        if (driver.findElements(menuAnchor).stream().anyMatch(WebElement::isDisplayed)) {
            target = wait.until(ExpectedConditions.elementToBeClickable(menuAnchor));
        } else {
            // Fallback for an older OrangeHRM build whose menu anchor does not carry the 5.x class.
            target = wait.until(ExpectedConditions.elementToBeClickable(menuLabel));
        }
        target.click();
        wait.until(ExpectedConditions.urlContains(expectedPath));
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) return "'" + value + "'";
        if (!value.contains("\"")) return "\"" + value + "\"";
        String[] parts = value.split("'");
        StringBuilder result = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) result.append(", \"'\", ");
            result.append("'").append(parts[i]).append("'");
        }
        return result.append(")").toString();
    }
}
