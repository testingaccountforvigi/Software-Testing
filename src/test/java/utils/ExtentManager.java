package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

/** Singleton ExtentReports manager. */
public final class ExtentManager {
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportDirectory = new File("reports");
            if (!reportDirectory.exists() && !reportDirectory.mkdirs()) {
                throw new IllegalStateException("Could not create reports directory.");
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter("reports/ExtentReport.html");
            sparkReporter.config().setDocumentTitle("OrangeHRM Automation Results");
            sparkReporter.config().setReportName("Project 10 - Candidate Registration");
            sparkReporter.config().setTheme(Theme.STANDARD);

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Application", "OrangeHRM Open Source Demo");
            extent.setSystemInfo("Module", "Recruitment - Candidates");
            extent.setSystemInfo("Project", "10 - Candidate Registration");
            extent.setSystemInfo("Browser", "Google Chrome");
        }
        return extent;
    }

    public static ExtentTest createTest(String testName) {
        ExtentTest test = getExtent().createTest(testName);
        TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
