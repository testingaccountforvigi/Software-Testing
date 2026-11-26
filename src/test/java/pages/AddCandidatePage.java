
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.io.File;
import java.time.Duration;
import java.util.List;

/**
 * Page Object for OrangeHRM Recruitment > Add Candidate.
 */
public class AddCandidatePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By addCandidateHeading = By.xpath(
            "//*[self::h5 or self::h6][normalize-space()='Add Candidate']"
    );

    private final By fullNameInputs = By.xpath(
            "//label[contains(normalize-space(.),'Full Name')]/following::input[position() <= 3]"
    );

    private final By saveButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Save']"
                    + " | //button[normalize-space()='Save']"
    );

    private final By fileInput = By.cssSelector("input[type='file']");

    public AddCandidatePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds())
        );
    }

    public void waitUntilFormIsReady() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(addCandidateHeading),
                ExpectedConditions.numberOfElementsToBeMoreThan(fullNameInputs, 2)
        ));

        System.out.println("[OrangeHRM] Add Candidate form is ready.");
    }

    public boolean isAddCandidateFormVisible() {
        try {
            return driver.findElements(addCandidateHeading)
                    .stream().anyMatch(WebElement::isDisplayed)
                    || driver.findElements(fullNameInputs).size() >= 3;
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public void enterText(String label, String value) {

        if (value == null) {
            return;
        }

        String normalized = label.trim().toLowerCase();

        switch (normalized) {
            case "first name":
                enterNamePart(0, value);
                return;

            case "middle name":
                enterNamePart(1, value);
                return;

            case "last name":
                enterNamePart(2, value);
                return;

            default:
                break;
        }

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(inputLocator(label))
        );

        input.click();
        input.clear();

        if (!value.isEmpty()) {
            input.sendKeys(value);
        }

        System.out.println("[OrangeHRM] Entered " + label + ": " + value);
    }

    private void enterNamePart(int index, String value) {

        String[] placeholders = {
                "First Name",
                "Middle Name",
                "Last Name"
        };

        By placeholderLocator = By.cssSelector(
                "input[placeholder='" + placeholders[index] + "']"
        );

        WebElement input;

        List<WebElement> matchingInputs =
                driver.findElements(placeholderLocator);

        if (!matchingInputs.isEmpty()) {

            input = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            placeholderLocator
                    )
            );

        } else {

            List<WebElement> nameInputs = wait.until(currentDriver -> {
                List<WebElement> found =
                        currentDriver.findElements(fullNameInputs);

                return found.size() >= 3 ? found : null;
            });

            input = nameInputs.get(index);
            wait.until(ExpectedConditions.visibilityOf(input));
        }

        input.click();
        input.clear();

        if (!value.isEmpty()) {
            input.sendKeys(value);
        }

        System.out.println(
                "[OrangeHRM] Entered " + placeholders[index] + ": " + value
        );
    }

    /**
     * Selects the first real option from an OrangeHRM custom dropdown.
     */
    public String selectFirstAvailableOption(String label) {

        By dropdown = By.xpath(
                "//label[normalize-space()=" + xpathLiteral(label)
                        + "]/following::div[contains(@class,'oxd-select-text')][1]"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(dropdown)
        ).click();

        By optionsLocator = By.xpath(
                "//div[contains(@class,'oxd-select-dropdown')]"
                        + "//div[contains(@class,'oxd-select-option')]"
                        + " | //*[@role='option']"
        );

        for (int attempt = 0; attempt < 4; attempt++) {

            List<WebElement> options =
                    driver.findElements(optionsLocator);

            for (int index = 0; index < options.size(); index++) {

                try {

                    List<WebElement> currentOptions =
                            driver.findElements(optionsLocator);

                    if (index >= currentOptions.size()) {
                        break;
                    }

                    WebElement option = currentOptions.get(index);
                    String optionText = option.getText().trim();

                    if (isPlaceholderOption(optionText)) {
                        continue;
                    }

                    option.click();

                    System.out.println(
                            "[OrangeHRM] Selected " + label + ": " + optionText
                    );

                    return optionText;

                } catch (StaleElementReferenceException ignored) {
                    break;
                }
            }
        }

        closeDropdown();

        System.out.println(
                "[OrangeHRM] No selectable option available for " + label
        );

        return "";
    }

    private boolean isPlaceholderOption(String text) {

        String normalized = text.toLowerCase();

        return text.isBlank()
                || normalized.equals("select")
                || normalized.equals("-- select --")
                || normalized.contains("no records")
                || normalized.contains("no options");
    }

    private void closeDropdown() {

        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (RuntimeException ignored) {
            // Dropdown may already be closed.
        }
    }

    /**
     * Uses JavaScript events so the React-controlled date input
     * receives the updated value.
     */
    public void enterApplicationDate(String dateValue) {

        By dateInput = By.xpath(
                "//label[contains(translate(normalize-space(.),"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
                        + "'date of application')]/following::input[1]"
                        + " | //input[contains(@placeholder,'yyyy')]"
        );

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(dateInput)
        );

        ((JavascriptExecutor) driver).executeScript(
                "const el=arguments[0];"
                        + "const value=arguments[1];"
                        + "const setter=Object.getOwnPropertyDescriptor("
                        + "window.HTMLInputElement.prototype,'value').set;"
                        + "setter.call(el,value);"
                        + "el.dispatchEvent(new Event('input',{bubbles:true}));"
                        + "el.dispatchEvent(new Event('change',{bubbles:true}));"
                        + "el.blur();",
                input,
                dateValue
        );

        String actualValue = input.getDomProperty("value");

        if (!dateValue.equals(actualValue)) {
            throw new IllegalStateException(
                    "Application date mismatch. Expected '"
                            + dateValue + "' but field contains '"
                            + actualValue + "'."
            );
        }

        System.out.println(
                "[OrangeHRM] Application date entered: " + actualValue
        );
    }

    public void uploadResume(String filePath) {

        File resume = new File(filePath);

        if (!resume.isFile()) {
            throw new IllegalArgumentException(
                    "Resume file does not exist: "
                            + resume.getAbsolutePath()
            );
        }

        WebElement upload = wait.until(
                ExpectedConditions.presenceOfElementLocated(fileInput)
        );

        try {

            upload.sendKeys(resume.getAbsolutePath());

        } catch (ElementNotInteractableException hiddenInput) {

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].style.display='block';"
                            + "arguments[0].style.visibility='visible';"
                            + "arguments[0].style.opacity='1';"
                            + "arguments[0].style.height='1px';"
                            + "arguments[0].style.width='1px';",
                    upload
            );

            upload.sendKeys(resume.getAbsolutePath());
        }

        System.out.println(
                "[OrangeHRM] Resume uploaded: " + resume.getName()
        );
    }

    public void enterNotes(String notes) {

        By notesArea = By.xpath(
                "//label[normalize-space()='Notes']/following::textarea[1]"
        );

        WebElement textarea = wait.until(
                ExpectedConditions.visibilityOfElementLocated(notesArea)
        );

        textarea.clear();
        textarea.sendKeys(notes);

        System.out.println("[OrangeHRM] Notes entered.");
    }

    public void acceptDataConsent() {

        By consentLabel = By.xpath(
                "//label[contains(normalize-space(.),'Consent to keep data')]"
        );

        List<WebElement> labels = driver.findElements(consentLabel);

        if (labels.isEmpty()) {
            System.out.println(
                    "[OrangeHRM] Consent checkbox not present on this form."
            );
            return;
        }

        WebElement label = wait.until(
                ExpectedConditions.visibilityOf(labels.get(0))
        );

        String forId = label.getAttribute("for");

        if (forId != null && !forId.isBlank()) {

            WebElement checkbox = driver.findElement(By.id(forId));

            if (!checkbox.isSelected()) {
                label.click();
            }

        } else {

            List<WebElement> checkboxes = label.findElements(
                    By.xpath(
                            "./preceding-sibling::input[@type='checkbox']"
                                    + " | ./following-sibling::input[@type='checkbox']"
                                    + " | ./ancestor::div[1]//input[@type='checkbox']"
                    )
            );

            if (!checkboxes.isEmpty()) {

                if (!checkboxes.get(0).isSelected()) {
                    label.click();
                }

            } else {
                label.click();
            }
        }

        System.out.println("[OrangeHRM] Consent handled.");
    }

    public void clickSave() {

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(saveButton)
        );

        button.click();

        System.out.println("[OrangeHRM] Save button clicked.");
    }

    /**
     * Returns browser-native validation text or OrangeHRM's inline error.
     */
    public String getFieldValidationMessage(String label) {

        try {

            WebElement field = getValidationField(label);

            String browserMessage = (String)
                    ((JavascriptExecutor) driver).executeScript(
                            "return arguments[0].validationMessage || '';",
                            field
                    );

            if (browserMessage != null && !browserMessage.isBlank()) {
                return browserMessage;
            }

        } catch (RuntimeException ignored) {
            // Continue with OrangeHRM inline validation.
        }

        try {

            WebElement field = getValidationField(label);

            WebElement group = field.findElement(
                    By.xpath("./ancestor::div[contains(@class,'oxd-input-group')][1]")
            );

            List<WebElement> errors = group.findElements(
                    By.cssSelector(".oxd-input-field-error-message, .oxd-text--alert")
            );

            for (WebElement error : errors) {
                if (error.isDisplayed() && !error.getText().isBlank()) {
                    return error.getText().trim();
                }
            }

        } catch (RuntimeException ignored) {
            // Try the general visible error fallback.
        }

        By anyVisibleError = By.xpath(
                "//*[contains(@class,'oxd-input-field-error-message')"
                        + " or contains(@class,'oxd-text--alert')]"
        );

        return driver.findElements(anyVisibleError)
                .stream()
                .filter(element -> {
                    try {
                        return element.isDisplayed();
                    } catch (StaleElementReferenceException ignored) {
                        return false;
                    }
                })
                .map(WebElement::getText)
                .filter(text -> !text.isBlank())
                .findFirst()
                .orElse("");
    }

    /**
     * Checks native HTML5 validity, ARIA invalid state and OrangeHRM errors.
     */
    public boolean isFieldInvalid(String label) {

        try {

            WebElement field = getValidationField(label);

            Boolean invalid = (Boolean)
                    ((JavascriptExecutor) driver).executeScript(
                            "return !arguments[0].validity.valid;",
                            field
                    );

            if (Boolean.TRUE.equals(invalid)) {
                return true;
            }

            String ariaInvalid = field.getAttribute("aria-invalid");

            if ("true".equalsIgnoreCase(ariaInvalid)) {
                return true;
            }

        } catch (RuntimeException ignored) {
            // Check OrangeHRM inline errors below.
        }

        return !getFieldValidationMessage(label).isBlank();
    }

    private WebElement getValidationField(String label) {

        String normalized = label.trim().toLowerCase();

        switch (normalized) {

            case "first name":
                return getNameField(0);

            case "last name":
                return getNameField(2);

            case "email":
                return wait.until(
                        ExpectedConditions.presenceOfElementLocated(
                                inputLocator("Email")
                        )
                );

            default:
                throw new IllegalArgumentException(
                        "Unsupported validation field: " + label
                );
        }
    }

    private WebElement getNameField(int index) {

        String[] placeholders = {
                "First Name",
                "Middle Name",
                "Last Name"
        };

        By placeholderLocator = By.cssSelector(
                "input[placeholder='" + placeholders[index] + "']"
        );

        List<WebElement> matching =
                driver.findElements(placeholderLocator);

        if (!matching.isEmpty()) {
            return matching.get(0);
        }

        List<WebElement> inputs = wait.until(currentDriver -> {
            List<WebElement> found =
                    currentDriver.findElements(fullNameInputs);

            return found.size() >= 3 ? found : null;
        });

        return inputs.get(index);
    }

    public boolean hasAnyValidationMessage() {

        By errors = By.xpath(
                "//*[contains(@class,'oxd-input-field-error-message')]"
        );

        return driver.findElements(errors)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public String getVisiblePageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    private By inputLocator(String label) {

        String normalized = label.trim().toLowerCase();

        String actualLabel = switch (normalized) {
            case "application date", "date of application" ->
                    "Date of Application";
            default -> label;
        };

        By labelLocator = By.xpath(
                "//label[normalize-space()=" + xpathLiteral(actualLabel)
                        + " or normalize-space()="
                        + xpathLiteral(actualLabel + "*")
                        + "]/following::input[1]"
        );

        if (!driver.findElements(labelLocator).isEmpty()) {
            return labelLocator;
        }

        return switch (normalized) {

            case "email" -> By.xpath(
                    "//label[contains(normalize-space(.),'Email')]/following::input[1]"
            );

            case "contact number" -> By.xpath(
                    "//label[contains(normalize-space(.),'Contact Number')]/following::input[1]"
            );

            case "keywords" -> By.xpath(
                    "//label[normalize-space()='Keywords']/following::input[1]"
            );

            default -> throw new IllegalArgumentException(
                    "Unsupported Add Candidate text field: " + label
            );
        };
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
