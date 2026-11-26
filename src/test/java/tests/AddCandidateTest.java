
package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AddCandidatePage;
import pages.CandidateListPage;
import pages.CandidateProfilePage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Project 10: OrangeHRM Candidate Registration Automation.
 *
 * Technology:
 * Java 17, Selenium WebDriver, Maven, TestNG and Page Object Model.
 */
public class AddCandidateTest extends BaseTest {

    @DataProvider(name = "candidateData")
    public Object[][] candidateData() {

        return new Object[][]{
                {"Asha", "QA", "Patel", "9823456710"},
                {"Rohan", "Dev", "Mehta", "9812345670"},
                {"Mira", "Automation", "Shah", "9898765432"},
                {"Aarav", "", "Iyer", "9876501234"}
        };
    }

    @DataProvider(name = "requiredCandidateFields")
    public Object[][] requiredCandidateFields() {

        return new Object[][]{
                {"First Name"},
                {"Last Name"},
                {"Email"}
        };
    }

    /**
     * Test 1-4: Register candidates with valid data.
     */
    @Test(
            dataProvider = "candidateData",
            description = "Register candidates using valid candidate information"
    )
    public void addCandidateWithValidData(
            String first,
            String middle,
            String last,
            String contactNumber
    ) {

        String unique = uniqueToken();

        String firstName = "QA" + unique + first;

        String email = "qa.candidate."
                + unique.toLowerCase()
                + "@example.com";

        String fullName = firstName + " " + middle + " " + last;

        CandidateListPage candidateList = openCandidateList();

        AddCandidatePage addCandidate =
                candidateList.clickAddCandidate();

        fillCompleteCandidateForm(
                addCandidate,
                firstName,
                middle,
                last,
                email,
                contactNumber,
                "Automation, Selenium, Java",
                "Candidate created by Project 10 automated testing."
        );

        extentTest.info(
                "Submitting candidate registration for: " + fullName
        );

        addCandidate.clickSave();

        // Verify this candidate immediately after creating it.
        CandidateListPage listAfterSave =
                new CandidateListPage(driver);

        listAfterSave.searchByText(firstName);

        Assert.assertTrue(
                listAfterSave.isCandidateVisible(firstName),
                "The newly registered candidate should appear in search results."
        );

        Assert.assertTrue(
                listAfterSave.getCandidateTableText().contains(firstName),
                "Candidate table should contain the submitted name."
        );

        extentTest.pass(
                "Candidate saved and verified: " + fullName
        );
    }

    /**
     * Test 5-7: Validate mandatory candidate fields.
     */
    @Test(
            dataProvider = "requiredCandidateFields",
            description = "Validate mandatory candidate registration fields"
    )
    public void validateRequiredCandidateFields(String missingField) {

        AddCandidatePage page =
                openCandidateList().clickAddCandidate();

        String unique = uniqueToken();

        String firstName = missingField.equals("First Name")
                ? ""
                : "Required" + unique;

        String lastName = missingField.equals("Last Name")
                ? ""
                : "Check";

        String email = missingField.equals("Email")
                ? ""
                : "required."
                + unique.toLowerCase()
                + "@example.com";

        page.enterText("First Name", firstName);
        page.enterText("Last Name", lastName);
        page.enterText("Email", email);

        page.clickSave();

        // Check native browser validity and OrangeHRM validation.
        Assert.assertTrue(
                page.isFieldInvalid(missingField),
                "The form should reject missing " + missingField + "."
        );

        Assert.assertTrue(
                page.isAddCandidateFormVisible(),
                "The form should remain open when a required field is missing."
        );

        extentTest.pass(
                "Required-field validation verified: " + missingField
        );
    }

    /**
     * Test 8: Verify Candidate List filter controls.
     */
    @Test(
            description = "Verify candidate list filters and input controls"
    )
    public void verifyCandidateListFilterControls() {

        CandidateListPage candidateList = openCandidateList();

        candidateList.openFilterPanel();

        String[] visibleFields = {
                "Job Title",
                "Vacancy",
                "Hiring Manager",
                "Status",
                "Candidate Name",
                "Keywords",
                "Date of Application",
                "Method of Application"
        };

        for (String field : visibleFields) {

            Assert.assertTrue(
                    candidateList.isFilterFieldVisible(field),
                    "Expected filter field is missing: " + field
            );

            System.out.println(
                    "[TEST] Filter field verified: " + field
            );
        }

        Assert.assertTrue(
                candidateList.isFilterInputVisible("Candidate Name"),
                "Candidate Name filter should accept text."
        );

        Assert.assertTrue(
                candidateList.isFilterInputVisible("Keywords"),
                "Keywords filter should accept text."
        );

        candidateList.typeAndClearFilterInput(
                "Candidate Name",
                "Automation Candidate"
        );

        candidateList.typeAndClearFilterInput(
                "Keywords",
                "Java Selenium"
        );

        candidateList.typeAndClearApplicationDateRange(
                "2026-01-01",
                "2026-11-26"
        );

        candidateList.resetFilters();

        extentTest.pass(
                "Candidate filters, text fields, date range and Reset verified."
        );
    }

    /**
     * Test 9: Reject malformed email addresses.
     */
    @Test(
            description = "Validate malformed email address"
    )
    public void validateMalformedEmailAddress() {

        AddCandidatePage page =
                openCandidateList().clickAddCandidate();

        String unique = uniqueToken();

        page.enterText(
                "First Name",
                "Email" + unique
        );

        page.enterText(
                "Last Name",
                "Validation"
        );

        page.enterText(
                "Email",
                "not-an-email-address"
        );

        page.clickSave();

        Assert.assertTrue(
                page.isFieldInvalid("Email"),
                "OrangeHRM or browser should reject the malformed email."
        );

        Assert.assertTrue(
                page.isAddCandidateFormVisible(),
                "The form should remain open after invalid email submission."
        );

        extentTest.pass(
                "Malformed email validation verified."
        );
    }

    /**
     * Test 10: Create a candidate, search for that same candidate,
     * open the profile and verify submitted information.
     *
     * This test does not depend on candidates created by other tests.
     */
    @Test(
            description = "Create, search and verify a candidate profile"
    )
    public void searchCandidateAndVerifyProfile() {

        String unique = uniqueToken();

        String firstName = "Profile" + unique;
        String middleName = "Automation";
        String lastName = "Verification";

        String email = "profile."
                + unique.toLowerCase()
                + "@example.com";

        String contact = "9876543210";

        String keywords = "Profile, Selenium, Regression";

        String notes = "Profile verification note " + unique;

        // STEP 1: Open candidate registration form.
        CandidateListPage candidateList = openCandidateList();

        AddCandidatePage addCandidate =
                candidateList.clickAddCandidate();

        // STEP 2: Fill this test's own unique candidate.
        fillCompleteCandidateForm(
                addCandidate,
                firstName,
                middleName,
                lastName,
                email,
                contact,
                keywords,
                notes
        );

        // STEP 3: Save candidate.
        addCandidate.clickSave();

        extentTest.info(
                "Candidate submitted: " + firstName
        );

        // STEP 4: Return to Candidates list and search for the same candidate.
        CandidateListPage listAfterSave =
                new CandidateListPage(driver);

        listAfterSave.searchByText(firstName);

        Assert.assertTrue(
                listAfterSave.isCandidateVisible(firstName),
                "The candidate created by this test must appear in search results."
        );

        Assert.assertTrue(
                listAfterSave.getCandidateTableText().contains(firstName),
                "Candidate list should display the newly created candidate."
        );

        extentTest.pass(
                "New candidate found in Candidates list."
        );

        // STEP 5: Open that candidate's profile.
        CandidateProfilePage profile =
                listAfterSave.openCandidateByName(firstName);

        Assert.assertTrue(
                profile.isProfileVisible(),
                "Candidate profile should open successfully."
        );

        // STEP 6: Verify submitted details.
        Assert.assertTrue(
                profile.containsText(firstName),
                "Profile should display the candidate first name."
        );

        Assert.assertTrue(
                profile.containsText(email),
                "Profile should display the submitted email."
        );

        Assert.assertTrue(
                profile.containsText(contact),
                "Profile should display the submitted contact number."
        );

        Assert.assertTrue(
                profile.containsText("sample_resume.txt"),
                "Profile should display the uploaded resume filename."
        );

        Assert.assertTrue(
                profile.containsText("Regression"),
                "Profile should display the submitted keywords."
        );

        Assert.assertTrue(
                profile.containsText(notes),
                "Profile should display the submitted notes."
        );

        extentTest.pass(
                "Candidate created, searched and all profile details verified."
        );
    }

    /**
     * Common method to fill the complete Add Candidate form.
     */
    private void fillCompleteCandidateForm(
            AddCandidatePage page,
            String firstName,
            String middleName,
            String lastName,
            String email,
            String contactNumber,
            String keywords,
            String notes
    ) {

        System.out.println(
                "\n[TEST] Starting candidate form filling..."
        );

        page.enterText("First Name", firstName);

        page.enterText("Middle Name", middleName);

        page.enterText("Last Name", lastName);

        String vacancy =
                page.selectFirstAvailableOption("Vacancy");

        if (vacancy.isBlank()) {

            extentTest.info(
                    "No selectable vacancy is currently configured in the public demo."
            );

        } else {

            extentTest.info(
                    "Selected vacancy: " + vacancy
            );
        }

        page.enterText("Email", email);

        page.enterText("Contact Number", contactNumber);

        page.uploadResume(
                "src/test/resources/testdata/sample_resume.txt"
        );

        page.enterText("Keywords", keywords);

        // The supplied OrangeHRM form uses yyyy-dd-MM.
        String applicationDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyy-dd-MM")
        );

        page.enterApplicationDate(applicationDate);

        page.enterNotes(notes);

        page.acceptDataConsent();

        System.out.println(
                "[TEST] Candidate form filling completed."
        );

        extentTest.pass(
                "Candidate form fields filled successfully."
        );
    }

    /**
     * Generates a unique identifier for every test candidate.
     */
    private String uniqueToken() {

        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }
}
