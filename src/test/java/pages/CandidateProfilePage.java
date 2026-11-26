
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Page Object for OrangeHRM Candidate Profile.
 */
public class CandidateProfilePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CandidateProfilePage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds())
        );

        wait.until(
                ExpectedConditions.presenceOfElementLocated(By.tagName("body"))
        );

        openFullProfileWhenPreviewIsShown();
    }

    /**
     * Opens the full profile if OrangeHRM displays a preview.
     */
    private void openFullProfileWhenPreviewIsShown() {

        By openInNewTabButton = By.xpath(
                "//button[contains(normalize-space(.),'Open Candidate in New Tab')]"
                        + " | //a[contains(normalize-space(.),'Open Candidate in New Tab')]"
                        + " | //*[@title='Open Candidate in New Tab'"
                        + " or @aria-label='Open Candidate in New Tab']"
                        + " | //button[.//*[contains(@class,'box-arrow-up-right')"
                        + " or contains(@class,'external-link')]]"
        );

        List<WebElement> buttons =
                driver.findElements(openInNewTabButton);

        WebElement button = buttons.stream()
                .filter(element -> {
                    try {
                        return element.isDisplayed() && element.isEnabled();
                    } catch (StaleElementReferenceException ignored) {
                        return false;
                    }
                })
                .findFirst()
                .orElse(null);

        if (button == null) {
            return;
        }

        Set<String> existingHandles = driver.getWindowHandles();

        button.click();

        try {

            wait.until(currentDriver ->
                    currentDriver.getWindowHandles().size()
                            > existingHandles.size()
            );

            for (String handle : driver.getWindowHandles()) {

                if (!existingHandles.contains(handle)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }

        } catch (org.openqa.selenium.TimeoutException ignored) {
            // Some OrangeHRM versions open the profile in the same tab.
        }

        wait.until(
                ExpectedConditions.presenceOfElementLocated(By.tagName("body"))
        );
    }

    public boolean isProfileVisible() {

        try {

            String url = driver.getCurrentUrl();

            String bodyText = driver.findElement(
                    By.tagName("body")
            ).getText();

            return url.contains("viewCandidate")
                    || bodyText.contains("Candidate Details")
                    || bodyText.contains("Candidate Profile")
                    || bodyText.contains("Application Stage");

        } catch (RuntimeException exception) {
            return false;
        }
    }

    /**
     * Collects visible page text and actual values from form controls.
     * Important: getText() does not read input values.
     */
    public String getProfileText() {

        wait.until(
                ExpectedConditions.presenceOfElementLocated(By.tagName("body"))
        );

        StringBuilder content = new StringBuilder();

        content.append(
                driver.findElement(By.tagName("body")).getText()
        );

        List<WebElement> controls = driver.findElements(
                By.cssSelector(
                        "input, textarea, select, [contenteditable='true']"
                )
        );

        for (WebElement control : controls) {

            try {

                String value = control.getDomProperty("value");

                if (value == null || value.isBlank()) {
                    value = control.getAttribute("value");
                }

                if (value == null || value.isBlank()) {
                    value = control.getText();
                }

                if (value != null && !value.isBlank()) {
                    content.append("\n").append(value.trim());
                }

            } catch (StaleElementReferenceException ignored) {
                // React may replace controls while the page is rendering.
            }
        }

        return content.toString();
    }

    /**
     * Case-insensitive comparison of visible text and form-control values.
     */
    public boolean containsText(String expectedText) {

        if (expectedText == null || expectedText.isBlank()) {
            return false;
        }

        String expected = expectedText.trim()
                .toLowerCase();

        try {

            return wait.until(currentDriver -> {

                try {

                    String actual = getProfileText()
                            .toLowerCase();

                    return actual.contains(expected);

                } catch (StaleElementReferenceException ignored) {
                    return false;
                }
            });

        } catch (org.openqa.selenium.TimeoutException timeout) {

            System.out.println(
                    "[OrangeHRM] Could not find profile value: "
                            + expectedText
            );

            System.out.println(
                    "[OrangeHRM] Actual profile content:\n"
                            + getProfileText()
            );

            return false;
        }
    }

    public boolean hasLinkTarget(String hostFragment) {

        By link = By.xpath(
                "//a[contains(@href," + xpathLiteral(hostFragment) + ")]"
        );

        return driver.findElements(link).stream()
                .anyMatch(element -> {
                    try {
                        return element.isDisplayed();
                    } catch (StaleElementReferenceException ignored) {
                        return false;
                    }
                });
    }

    public boolean hasSection(String sectionName) {

        By section = By.xpath(
                "//*[self::a or self::button or self::span"
                        + " or self::div or self::h6]"
                        + "[normalize-space()="
                        + xpathLiteral(sectionName) + "]"
        );

        return driver.findElements(section).stream()
                .anyMatch(element -> {
                    try {
                        return element.isDisplayed();
                    } catch (StaleElementReferenceException ignored) {
                        return false;
                    }
                });
    }

    public void openSection(String sectionName) {

        String text = xpathLiteral(sectionName);

        By clickableSection = By.xpath(
                "//a[normalize-space()=" + text + "]"
                        + " | //button[normalize-space()=" + text + "]"
                        + " | //*[@role='tab' and normalize-space()=" + text + "]"
                        + " | //span[normalize-space()=" + text
                        + "]/ancestor::*[self::a or self::button or @role='tab'][1]"
                        + " | //span[normalize-space()=" + text + "]"
        );

        List<WebElement> elements = wait.until(currentDriver -> {

            List<WebElement> visible =
                    currentDriver.findElements(clickableSection)
                            .stream()
                            .filter(element -> {
                                try {
                                    return element.isDisplayed();
                                } catch (StaleElementReferenceException ignored) {
                                    return false;
                                }
                            })
                            .toList();

            return visible.isEmpty() ? null : visible;
        });

        wait.until(
                ExpectedConditions.elementToBeClickable(elements.get(0))
        ).click();
    }

    public boolean isResumeSectionAvailable() {

        return hasSection("Resume")
                || getProfileText().contains("Replace Resume");
    }

    private String xpathLiteral(String value) {

        if (!value.contains("'")) {
            return "'" + value + "'";
        }

        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        String[] parts = value.split("'");

        StringBuilder result = new StringBuilder("concat(");

        for (int i = 0; i < parts.length; i++) {

            if (i > 0) {
                result.append(", \"'\", ");
            }

            result.append("'").append(parts[i]).append("'");
        }

        return result.append(")").toString();
    }
}
