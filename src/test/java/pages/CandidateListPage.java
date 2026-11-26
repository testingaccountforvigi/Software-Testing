package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.List;

/** Page Object for Recruitment > Candidates: filters, results and profile navigation. */
public class CandidateListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By candidatesTab = By.xpath(
            "//a[contains(@href,'/recruitment/viewCandidates')]"
                    + " | //a[normalize-space()='Candidates']"
                    + " | //button[normalize-space()='Candidates']"
    );

    private final By addCandidateButton = By.xpath(
            "//button[contains(normalize-space(.),'Add Candidate')]"
                    + " | //button[normalize-space()='+ Add']"
                    + " | //button[normalize-space()='Add']"
                    + " | //a[contains(normalize-space(.),'Add Candidate')]"
    );

    private final By candidateNameInput = By.xpath(
            "//label[normalize-space()='Candidate Name']/following::input[1]"
                    + " | //input[@placeholder='Type for hints...']"
    );
    private final By keywordsInput = By.xpath(
            "//label[normalize-space()='Keywords']/following::input[1]"
    );
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By tableBody = By.cssSelector(".oxd-table-body");

    public CandidateListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds())
        );
    }

    /** Opens the Candidates tab; falls back to the authenticated route if needed. */
    public void openCandidatesSection() {
        if (isCandidatesRoute()) {
            waitForCandidateList();
            return;
        }

        try {
            WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(candidatesTab));
            tab.click();
            waitForCandidateList();
        } catch (TimeoutException | StaleElementReferenceException
                 | org.openqa.selenium.ElementClickInterceptedException navigationProblem) {
            navigateToCandidatesRoute();
        }

        if (!isOnCandidatesPage()) {
            navigateToCandidatesRoute();
        }
        System.out.println("[OrangeHRM] Candidates page ready: " + driver.getCurrentUrl());
    }

    public AddCandidatePage clickAddCandidate() {
        ensureCandidatesPage();
        WebElement button = waitForVisibleAddButton();
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", button
        );
        try {
            wait.until(ExpectedConditions.elementToBeClickable(button)).click();
        } catch (org.openqa.selenium.ElementClickInterceptedException intercepted) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }

        AddCandidatePage page = new AddCandidatePage(driver);
        page.waitUntilFormIsReady();
        System.out.println("[OrangeHRM] Add Candidate form opened.");
        return page;
    }

    /** The current OrangeHRM demo displays the filter panel expanded by default. */
    public void openFilterPanel() {
        ensureCandidatesPage();
        wait.until(ExpectedConditions.visibilityOfElementLocated(candidateNameInput));
        System.out.println("[OrangeHRM] Candidate filter panel is visible.");
    }

    /** Searches using the real Candidate Name field shown in the supplied screenshot. */
    public void searchByText(String text) {
        ensureCandidatesPage();
        openFilterPanel();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(candidateNameInput)
        );
        input.clear();
        input.sendKeys(text);

        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableBody));

        System.out.println("[OrangeHRM] Candidate search executed: " + text);
    }

    public void resetFilters() {
        ensureCandidatesPage();
        wait.until(ExpectedConditions.elementToBeClickable(resetButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(candidateNameInput));
        System.out.println("[OrangeHRM] Candidate filters reset.");
    }

    public boolean isFilterFieldVisible(String fieldLabel) {
        By locator = By.xpath(
                "//label[normalize-space()=" + xpathLiteral(fieldLabel) + "]"
                        + " | //span[normalize-space()=" + xpathLiteral(fieldLabel) + "]"
                        + " | //div[normalize-space()=" + xpathLiteral(fieldLabel) + "]"
        );
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isFilterInputVisible(String fieldLabel) {
        return driver.findElements(filterInputLocator(fieldLabel))
                .stream().anyMatch(WebElement::isDisplayed);
    }

    public void typeAndClearFilterInput(String fieldLabel, String value) {
        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(filterInputLocator(fieldLabel))
        );
        input.clear();
        input.sendKeys(value);
        if (!value.equals(input.getAttribute("value"))) {
            throw new IllegalStateException("Filter field did not retain entered value: " + fieldLabel);
        }
        input.clear();
        System.out.println("[OrangeHRM] Filter tested: " + fieldLabel);
    }

    /** Exercises the two date inputs under the Date of Application filter. */
    public void typeAndClearApplicationDateRange(String from, String to) {
        By dateInputs = By.xpath(
                "//label[normalize-space()='Date of Application']/following::input[position() <= 2]"
        );
        List<WebElement> inputs = wait.until(currentDriver -> {
            List<WebElement> found = currentDriver.findElements(dateInputs);
            return found.size() >= 2 ? found : null;
        });
        inputs.get(0).clear();
        inputs.get(0).sendKeys(from);
        inputs.get(1).clear();
        inputs.get(1).sendKeys(to);
        inputs.get(0).clear();
        inputs.get(1).clear();
        System.out.println("[OrangeHRM] Application date range fields tested.");
    }

    /** Selects an available value in a custom filter dropdown, if one is configured. */
    public String selectFirstAvailableFilterOption(String fieldLabel) {
        By dropdown = By.xpath(
                "//label[normalize-space()=" + xpathLiteral(fieldLabel)
                        + "]/following::div[contains(@class,'oxd-select-text')][1]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(dropdown)).click();
        By optionsLocator = By.xpath(
                "//div[contains(@class,'oxd-select-dropdown')]//div[contains(@class,'oxd-select-option')]"
        );

        for (int attempt = 0; attempt < 3; attempt++) {
            List<WebElement> options = driver.findElements(optionsLocator);
            for (int index = 0; index < options.size(); index++) {
                try {
                    List<WebElement> current = driver.findElements(optionsLocator);
                    if (index >= current.size()) break;
                    WebElement option = current.get(index);
                    String text = option.getText().trim();
                    if (!text.isBlank() && !text.toLowerCase().contains("select")
                            && !text.toLowerCase().contains("no records")) {
                        option.click();
                        return text;
                    }
                } catch (StaleElementReferenceException ignored) {
                    break;
                }
            }
        }
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (RuntimeException ignored) {
            // Dropdown may already have closed.
        }
        return "";
    }

    public boolean isCandidateVisible(String candidateNameOrFirstName) {
        ensureCandidatesPage();
        String value = xpathLiteral(candidateNameOrFirstName);
        By candidateCell = By.xpath(
                "//div[contains(@class,'oxd-table-cell') and contains(normalize-space(.),"
                        + value + ")]"
        );
        try {
            return wait.until(currentDriver -> currentDriver.findElements(candidateCell)
                    .stream().anyMatch(WebElement::isDisplayed));
        } catch (TimeoutException timeout) {
            return false;
        }
    }

    public CandidateProfilePage openCandidateByName(String candidateNameOrFirstName) {
        ensureCandidatesPage();
        String value = xpathLiteral(candidateNameOrFirstName);
        By candidateCell = By.xpath(
                "//div[contains(@class,'oxd-table-cell') and contains(normalize-space(.),"
                        + value + ")]"
        );
        WebElement candidate = wait.until(
                ExpectedConditions.elementToBeClickable(candidateCell)
        );
        candidate.click();
        return new CandidateProfilePage(driver);
    }

    public String getCandidateTableText() {
        ensureCandidatesPage();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(tableBody)).getText();
    }

    public boolean isOnCandidatesPage() {
        return isCandidatesRoute()
                && driver.findElements(addCandidateButton).stream().anyMatch(WebElement::isDisplayed);
    }

    private boolean isCandidatesRoute() {
        return driver.getCurrentUrl().contains("/recruitment/viewCandidates");
    }

    /** Saving a candidate may leave the browser on its profile view; return to the list first. */
    private void ensureCandidatesPage() {
        if (!isCandidatesRoute() || driver.findElements(candidateNameInput).stream()
                .noneMatch(WebElement::isDisplayed)) {
            navigateToCandidatesRoute();
        }
        waitForCandidateList();
    }

    private void navigateToCandidatesRoute() {
        String url = ConfigReader.getBaseUrl() + "/web/index.php/recruitment/viewCandidates";
        System.out.println("[OrangeHRM] Navigating to Candidates list: " + url);
        driver.navigate().to(url);
        waitForCandidateList();
    }

    private void waitForCandidateList() {
        wait.until(currentDriver -> {
            try {
                boolean addVisible = currentDriver.findElements(addCandidateButton)
                        .stream().anyMatch(element -> {
                            try {
                                return element.isDisplayed() && element.isEnabled();
                            } catch (StaleElementReferenceException ignored) {
                                return false;
                            }
                        });
                boolean filterVisible = currentDriver.findElements(candidateNameInput)
                        .stream().anyMatch(element -> {
                            try {
                                return element.isDisplayed();
                            } catch (StaleElementReferenceException ignored) {
                                return false;
                            }
                        });
                return addVisible && filterVisible;
            } catch (StaleElementReferenceException ignored) {
                return false;
            }
        });
    }

    private WebElement waitForVisibleAddButton() {
        return wait.until(currentDriver -> {
            for (WebElement element : currentDriver.findElements(addCandidateButton)) {
                try {
                    if (element.isDisplayed() && element.isEnabled()) return element;
                } catch (StaleElementReferenceException ignored) {
                    // Re-query on the next wait poll.
                }
            }
            return null;
        });
    }

    private By filterInputLocator(String fieldLabel) {
        if (fieldLabel.equalsIgnoreCase("Candidate Name")) {
            return candidateNameInput;
        }
        if (fieldLabel.equalsIgnoreCase("Keywords")) {
            return keywordsInput;
        }
        return By.xpath(
                "//label[normalize-space()=" + xpathLiteral(fieldLabel) + "]/following::input[1]"
        );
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
