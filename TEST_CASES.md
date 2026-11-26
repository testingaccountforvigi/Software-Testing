# Project 10 - Test Case Coverage

Application: OrangeHRM Open Source Demo  
Module: Recruitment > Candidates  
Project: Candidate Registration  
Browser: Google Chrome  
Automation stack: Java, Maven, Selenium WebDriver, TestNG, Extent Reports

## A. Login and navigation

| ID | Test | Expected result |
|---|---|---|
| TC-001 | Open the OrangeHRM login page | Login form is displayed |
| TC-002 | Log in using the demo administrator account | Dashboard is displayed |
| TC-003 | Open Recruitment | Recruitment module opens |
| TC-004 | Open Candidates | Candidate list is displayed |

## B. Candidate registration form

| ID | Field/control | Test coverage |
|---|---|---|
| TC-005 | First Name | Populated with valid text; required-field validation when blank |
| TC-006 | Middle Name | Populated with valid text; optional field |
| TC-007 | Last Name | Populated with valid text; required-field validation when blank |
| TC-008 | Vacancy | Opens dropdown and selects the first configured option when available |
| TC-009 | Select Resume | Uploads a supported `.txt` resume file |
| TC-010 | Date of Application | Enters the current date using the field's displayed date pattern |
| TC-011 | Email | Populated with unique valid email; required-field and malformed-email validation |
| TC-012 | Contact Number | Populated with a 10-digit test contact number |
| TC-013 | Facebook | Populated with a URL |
| TC-014 | X (Twitter) | Populated with a URL |
| TC-015 | LinkedIn | Populated with a URL |
| TC-016 | Keywords | Populated with comma-separated skill keywords |
| TC-017 | Candidate Source | Opens dropdown and selects the first configured option when available |
| TC-018 | Notes | Populated with candidate notes and checked in the profile |
| TC-019 | Save | Candidate is saved and appears in the candidate list |

## C. Candidate list

| ID | Test | Expected result |
|---|---|---|
| TC-020 | Search Text filter | Candidate can be found by a unique first name |
| TC-021 | Candidate, Job Title, Job Vacancy, Date Applied From/To, Candidate Source | Each documented text/type-ahead filter is located and accepts test input; values are cleared without applying a restrictive filter |
| TC-022 | Candidate Consent | Dropdown is opened and a selectable option is chosen when available |
| TC-023 | Candidate filter toggles/checkboxes | Active Vacancies Only, Show Active Candidates, Show Candidates With Source, Search Inside Resume, Show Archived Candidates, and Make Filter Default controls are checked for visibility |
| TC-024 | Candidate result | Matching candidate row is visible |
| TC-025 | Open candidate from results | Candidate preview's Open Candidate in New Tab action is handled and full candidate profile opens |

## D. Candidate profile

| ID | Test | Expected result |
|---|---|---|
| TC-026 | Details section | Details section is available and submitted name/email/contact/keywords/social links are checked |
| TC-027 | Resume section | Resume section is available |
| TC-028 | Notes section | Notes section is available and submitted note is displayed |

## E. Assignment guideline mapping

| PDF guideline | Implementation |
|---|---|
| Use BaseTest, LoginPage, NavigationBar | `base/BaseTest.java`, `pages/LoginPage.java`, `pages/NavigationBar.java` |
| Exactly 3 business Page Objects | `AddCandidatePage`, `CandidateProfilePage`, `CandidateListPage` |
| Use TestNG | `tests/AddCandidateTest.java`, `testng.xml` |
| Use DataProvider | `candidateData`, `requiredCandidateFields` |
| Use Extent Reports | `utils/ExtentManager.java` and `BaseTest` |
| Use Explicit Waits | `WebDriverWait` in Page Objects and framework |
| Meaningful assertions | Assertions for field validation, list result, candidate profile and saved data |
| Follow POM principles | Web locators and page actions remain in Page Objects |

## Notes

OrangeHRM's live demo data is shared and may be reset. Test candidates use unique values to minimize collisions. The tests intentionally do not delete records. Vacancy and Candidate Source values are populated by each demo installation and can differ over time.
