# OrangeHRM - Project 10: Candidate Registration

A Java + Maven + Selenium WebDriver + TestNG automation project for the **Candidate Registration (Recruitment Module)** assignment.

This project follows the structure and requirements in the supplied `miniproject.pdf`:

- Uses the shared framework classes: `BaseTest`, `LoginPage`, `NavigationBar`, `DriverFactory`, and `ExtentManager`.
- Contains **exactly three business Page Objects**: `AddCandidatePage`, `CandidateProfilePage`, and `CandidateListPage`.
- Uses TestNG and `@DataProvider` for data-driven testing.
- Uses Extent Reports, explicit waits, assertions, and Page Object Model.
- Runs in Google Chrome. Selenium Manager resolves the compatible ChromeDriver automatically.

## 1. Website and demo login

- Base URL: <https://opensource-demo.orangehrmlive.com>
- Login URL: <https://opensource-demo.orangehrmlive.com/web/index.php/auth/login>
- Demo username: `Admin`
- Demo password: `admin123`

These demo credentials are the ones printed in the assignment PDF. The project reads them from `src/test/resources/config.properties`; you can override them from Maven.

**Important:** This is a shared public demo environment. The tests create candidate records using unique synthetic names and email addresses. They do not automatically delete records, because deleting data from a shared demo would be destructive. The public demo may be reset or changed by OrangeHRM at any time.

## 2. Requirements on your Mac

Install:

1. Java JDK 17 or newer.
2. Apache Maven 3.9 or newer.
3. Google Chrome.
4. Internet access the first time Maven downloads dependencies and Selenium Manager resolves ChromeDriver.

On macOS with Homebrew, Maven can be installed with:

```bash
brew install maven
```

Check the installations in Terminal:

```bash
java -version
mvn -version
```

You should see Java 17+ and Maven 3.9+.

## 3. Run the complete test suite

1. Extract `OrangeHRM-Candidate-Registration.zip`.
2. Open Terminal and move into the extracted project folder:

```bash
cd OrangeHRM-Candidate-Registration
```

3. Run all tests:

```bash
mvn clean test
```

Chrome will open and the suite will log in. Each test then explicitly opens Recruitment, opens the Candidates tab, waits for the visible **+ Add Candidate** control, and only then starts its test steps. The suite currently contains 10 TestNG invocations, including the DataProvider rows. The console prints each navigation stage so a failure is visible instead of silently looking like the browser simply closed.

### Run Chrome headless

```bash
mvn clean test -Dheadless=true
```

### Override URL or login credentials

```bash
mvn clean test \
  -DbaseUrl=https://opensource-demo.orangehrmlive.com \
  -Dusername=Admin \
  -Dpassword=admin123
```

If the demo credentials are changed, replace the values with the credentials currently displayed by the official demo.

### Run only one TestNG test method

The suite is configured in `src/test/resources/testng.xml`. To run a single method, temporarily add an `include` under the class in that XML file, for example:

```xml
<classes>
  <class name="tests.AddCandidateTest">
    <methods>
      <include name="validateMalformedEmailAddress"/>
    </methods>
  </class>
</classes>
```

Remove the `methods` block to run the complete suite again.

## 4. Reports and screenshots

After execution:

- Extent HTML report: `reports/ExtentReport.html`
- Failure screenshots: `reports/screenshots/`
- TestNG/Surefire results: `target/surefire-reports/`

Open `reports/ExtentReport.html` in Chrome to view the report.

## 5. Project structure

```text
OrangeHRM-Candidate-Registration/
├── pom.xml
├── README.md
├── TEST_CASES.md
├── run-tests-mac-linux.sh
├── run-tests-windows.bat
├── reports/
│   └── screenshots/
└── src/
    └── test/
        ├── java/
        │   ├── base/
        │   │   └── BaseTest.java
        │   ├── pages/
        │   │   ├── AddCandidatePage.java
        │   │   ├── CandidateProfilePage.java
        │   │   ├── CandidateListPage.java
        │   │   ├── LoginPage.java
        │   │   └── NavigationBar.java
        │   ├── tests/
        │   │   └── AddCandidateTest.java
        │   └── utils/
        │       ├── ConfigReader.java
        │       ├── DriverFactory.java
        │       └── ExtentManager.java
        └── resources/
            ├── config.properties
            ├── testng.xml
            └── testdata/
                └── sample_resume.txt
```

The three project-specific business page objects are the three files named in Project 10. `LoginPage` and `NavigationBar` are framework objects explicitly supplied by the assignment.

## 6. Test coverage

The suite covers:

- Login and navigation to Recruitment > Candidates.
- Candidate registration with data-driven test records.
- All documented Add Candidate fields: First Name, Middle Name, Last Name, Vacancy, Resume, Date of Application, Email, Contact Number, Facebook, X (Twitter), LinkedIn, Keywords, Candidate Source, and Notes.
- Required-field validation for First Name, Last Name, and Email.
- Malformed email validation.
- Candidate list Search Text plus documented Candidate, Job Title, Job Vacancy, application-date, Candidate Source, Candidate Consent, and filter-toggle controls. The test inputs and clears text controls, selects a consent option when one is available, and reports optional controls that a particular live-demo build does not expose.
- Opening the candidate profile and checking Details, Resume, and Notes sections.
- Candidate details, email, and submitted notes verification.

The exact values offered by Vacancy and Candidate Source are environment data, so the page object selects the first available real option. If the demo has no configured option, those optional controls are left unselected and the report records that fact.

## 7. Important note about live-demo differences

The navigation locators target OrangeHRM 5.x main-menu anchors and the documented Recruitment > Candidates route (`/web/index.php/recruitment/viewCandidates`). The Candidates page is not treated as ready merely because the URL changes: the suite waits for the actual **+ Add Candidate** button. The date field is filled in the `dd-MM-yyyy` format visible in OrangeHRM’s published Add Candidate form, and required labels with a trailing asterisk are handled. If the Candidates tab is not found, the Page Object uses the authenticated direct route as a fallback. I cannot attach to your local Chrome session from this chat, so the next run on your Mac is still the final live execution check.

For diagnosis, run with Chrome left open after a failed test:

```bash
mvn clean test -DkeepBrowserOpenOnFailure=true
```

If a test fails during navigation, check the console output and the screenshot saved under `reports/screenshots/`. The failure message now includes the current URL, page title, and visible page text when the Candidates list does not load.

For a clean retry after a failed run, close any leftover Chrome window and run:

```bash
mvn clean test
```

## 8. How the candidate profile navigation works

OrangeHRM's Help Center explains that clicking a candidate can first display a candidate preview. The preview has an **Open Candidate in New Tab** action. `CandidateProfilePage` checks for that action, opens the full profile, and switches WebDriver to the newly opened tab when one is created. It then verifies the Details, Resume, and Notes sections.
