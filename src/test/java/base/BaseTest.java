
package base;

import com.aventstack.extentreports.ExtentTest;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import pages.CandidateListPage;
import pages.LoginPage;
import pages.NavigationBar;

import utils.DriverFactory;
import utils.ExtentManager;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Shared setup and teardown for all OrangeHRM automation tests.
 */
public class BaseTest {

    protected WebDriver driver;
    protected ExtentTest extentTest;

    @BeforeMethod(alwaysRun = true)
    public void setup(Method method) {

        extentTest = ExtentManager.createTest(method.getName());

        System.out.println(
                "\n========== START TEST: "
                        + method.getName()
                        + " =========="
        );

        driver = DriverFactory.getDriver();

        // Configure browser timeouts.
        driver.manage().timeouts()
                .implicitlyWait(Duration.ZERO);

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(60));

        driver.manage().timeouts()
                .scriptTimeout(Duration.ofSeconds(30));

        String loginUrl = utils.ConfigReader.getLoginUrl();

        try {

            driver.get(loginUrl);

        } catch (TimeoutException e) {

            System.out.println(
                    "[OrangeHRM] Page load timeout. Attempting to stop remaining loading..."
            );

            try {

                ((JavascriptExecutor) driver)
                        .executeScript("window.stop();");

            } catch (RuntimeException stopError) {

                extentTest.warning(
                        "Could not stop page loading: "
                                + stopError.getMessage()
                );
            }

            // Verify that Chrome is still responding.
            try {

                driver.getCurrentUrl();

            } catch (RuntimeException browserError) {

                throw new IllegalStateException(
                        "Chrome renderer stopped responding while opening login page.",
                        browserError
                );
            }
        }

        extentTest.info(
                "Opened OrangeHRM login page: " + loginUrl
        );

        // Login.
        LoginPage loginPage = new LoginPage(driver);

        loginPage.loginAsAdmin();

        extentTest.pass("Logged in successfully.");

        System.out.println(
                "[OrangeHRM] Login successful. Dashboard URL: "
                        + driver.getCurrentUrl()
        );
    }

    /**
     * Opens Recruitment and navigates to Candidates.
     */
    protected CandidateListPage openCandidateList() {

        extentTest.info(
                "Step 1: Open Recruitment from the main navigation."
        );

        System.out.println(
                "[OrangeHRM] Step 1/3: Opening Recruitment..."
        );

        new NavigationBar(driver).openRecruitment();

        System.out.println(
                "[OrangeHRM] Recruitment module URL: "
                        + driver.getCurrentUrl()
        );

        extentTest.info(
                "Step 2: Open the Candidates section."
        );

        System.out.println(
                "[OrangeHRM] Step 2/3: Opening Candidates..."
        );

        CandidateListPage candidates =
                new CandidateListPage(driver);

        candidates.openCandidatesSection();

        if (!candidates.isOnCandidatesPage()) {

            throw new IllegalStateException(
                    "Recruitment opened, but Candidates page is not ready. URL="
                            + driver.getCurrentUrl()
            );
        }

        extentTest.pass(
                "Candidates list is ready."
        );

        System.out.println(
                "[OrangeHRM] Step 3/3: Candidates page verified."
        );

        return candidates;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        try {

            if (extentTest != null) {

                if (result.getStatus() == ITestResult.SUCCESS) {

                    extentTest.pass(
                            "Test completed successfully."
                    );

                } else if (result.getStatus() == ITestResult.FAILURE) {

                    extentTest.fail(
                            result.getThrowable()
                    );

                    System.err.println(
                            "[OrangeHRM] TEST FAILED: "
                                    + result.getThrowable()
                    );

                    attachFailureScreenshot(
                            result.getName()
                    );

                } else if (result.getStatus() == ITestResult.SKIP) {

                    extentTest.skip(
                            "Test was skipped."
                    );
                }
            }

        } finally {

            boolean keepOpen =
                    result.getStatus() == ITestResult.FAILURE
                            && Boolean.parseBoolean(
                                    utils.ConfigReader.get(
                                            "keepBrowserOpenOnFailure",
                                            "false"
                                    )
                            );

            if (keepOpen) {

                System.out.println(
                        "[OrangeHRM] Keeping Chrome open for debugging."
                );

            } else {

                DriverFactory.quitDriver();
            }
        }
    }

    /**
     * Captures screenshots when a test fails.
     */
    private void attachFailureScreenshot(String testName) {

        if (driver == null) {
            return;
        }

        try {

            File screenshot =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.FILE);

            Path directory =
                    Path.of("reports", "screenshots");

            Files.createDirectories(directory);

            String timestamp =
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMdd_HHmmss_SSS"
                            )
                    );

            String safeName =
                    testName.replaceAll(
                            "[^a-zA-Z0-9_-]",
                            "_"
                    );

            Path destination =
                    directory.resolve(
                            safeName + "_" + timestamp + ".png"
                    );

            Files.copy(
                    screenshot.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            if (extentTest != null) {

                extentTest.addScreenCaptureFromPath(
                        destination.toString()
                );
            }

        } catch (IOException | RuntimeException e) {

            if (extentTest != null) {

                extentTest.warning(
                        "Could not attach failure screenshot: "
                                + e.getMessage()
                );
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReports() {

        ExtentManager.flush();
    }
}
