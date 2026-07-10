# Ditto Health Insurance (HDFC ERGO Optima Secure) - E2E TestNG Automation

Selenium + TestNG (Java) end-to-end automation for the buy journey on
`https://app.joinditto.in/fq`, with a data-driven Excel input file and an
auto-generated Excel execution report that captures **every test method**
run in the suite (pass/fail/skip, timings, and captured values).

## Project structure

```
DittoHealthInsuranceAutomation/
├── pom.xml
├── testdata/
│   └── TestData.xlsx                # Input test data (age, pincode, gender, etc.)
├── reports/
│   └── Ditto_Execution_Report.xlsx  # Generated after each run (auto-created)
├── src/main/java/com/ditto/automation/
│   ├── pages/DittoFlowPage.java     # All locators + page actions (POM)
│   └── utils/
│       ├── ExcelDataReader.java     # Reads TestData.xlsx
│       ├── TestDataModel.java       # POJO for one input row
│       ├── ExcelReportGenerator.java# Writes the Excel execution report
│       ├── TestStepResult.java      # POJO for one captured step result
│       ├── StepRemarksHolder.java   # Lets a test method attach a custom remark
│       └── WaitUtils.java           # Explicit-wait helpers
└── src/test/java/com/ditto/automation/
    ├── base/BaseTest.java           # Driver setup/teardown, test data load
    ├── listeners/TestResultListener.java # Captures EVERY @Test method result
    └── tests/DittoEndToEndTest.java # The 16-step end-to-end flow
```

## Prerequisites

- Java JDK 11+
- Maven 3.6+
- Google Chrome installed (ChromeDriver is auto-managed by WebDriverManager —
  no manual driver download needed)
- Internet access (site under test + Maven dependency download on first build)

## How the flow maps to the steps you gave

| # | Step | Method |
|---|------|--------|
| 1 | Open Chrome | Driver launched in `BaseTest` (`@BeforeSuite`) |
| 2 | Navigate to `/fq` | `step01_openLandingPage` |
| 3 | Wait for 'Optima Secure' visible | `step02_waitForOptimaSecureCard` |
| 4 | Click it, verify redirect to `/policy` | `step03_clickOptimaSecureCard` |
| 5 | Main Benefits section: Next (already enabled) | `step04_proceedPastMainBenefits` |
| 6 | Waiting Periods: Next, or Full list → popup → Close → Next | `step05_proceedPastWaitingPeriods` |
| 7 | Whats Not Covered: Next only (no Full list needed here) | `step06_proceedPastWhatsNotCovered` |
| 8 | Extra Benefits → Continue (scrolls into view if needed) | `step07_proceedPastExtraBenefits` |
| 9 | Select Self + Gender (+ any other family members), Next step | `step08_selectMemberAndGender` |
| 10 | Enter age + pincode | `step09_enterAgeAndPincode` |
| 11 | Existing policy question → No | `step10_answerExistingPolicyQuestion` |
| 12 | Calculate Premium | `step11_clickCalculatePremium` |
| 13 | Verify Buy this policy visible | `step12_verifyBuyPolicyButtonVisible` |
| 14 | Capture premium amount | `step13_capturePremiumAmount` |

The policy page (Main Benefits / Waiting Periods / Whats Not Covered / Extra
Benefits) is one continuous accordion - `flowPage.clickNextOrFullListThenNext()`
is reused for each section: if Next is already enabled it clicks straight
through; if not, it opens "Full list", closes the popup that appears, then
clicks Next. This means the Full-list branch only actually fires on whichever
section needs it (typically Waiting Periods) and is a safe no-op everywhere
else.

## Test data file (`testdata/TestData.xlsx`)

Sheet `TestData` columns:

| TestCaseID | Product | MemberRelation | Gender | Age | PinCode | ExistingHDFCPolicy | PlanDuration | Browser | Execute |
|---|---|---|---|---|---|---|---|---|---|
| TC_001 | Optima Secure | Self | Female | 31 | 400001 | No | 1 Year | chrome | Y |

Plus family-member columns (all optional - blank/No/0 means not included):

| IncludeSpouse | SpouseGender | SonCount | DaughterCount | IncludeFather | IncludeMother | IncludeFatherInLaw | IncludeMotherInLaw |
|---|---|---|---|---|---|---|---|
| Yes | Male | 1 | 1 | Yes | Yes | No | No |

- `IncludeSpouse` / `IncludeFather` / `IncludeMother` / `IncludeFatherInLaw` / `IncludeMotherInLaw`: Yes/No toggles for those members.
- `SonCount` / `DaughterCount`: 0-6, driven through the +/- counter on the page.
- Self is always selected by default on the "Who do you want to buy for" page - only its gender is set from `Gender`.

Only the first row with `Execute = Y` is used (the framework drives one linear
journey per run). Edit values here to change age/pincode/gender/family
composition without touching Java code. A `Notes` sheet inside the file
documents every column.

## Running the suite

`testng.xml` exists in two places for convenience:
- **Project root** (`DittoHealthInsuranceAutomation/testng.xml`) - right-click and
  "Run" directly from most IDEs (IntelliJ, Eclipse).
- **`src/test/resources/testng.xml`** - the copy Maven Surefire actually uses
  (configured in `pom.xml`).

Keep both in sync if you edit one.

```bash
cd DittoHealthInsuranceAutomation
mvn clean test
```

This will:
1. Read `testdata/TestData.xlsx`
2. Launch Chrome and run all 13 steps against the live site
3. Write `reports/Ditto_Execution_Report.xlsx` regardless of pass/fail

To run headless (e.g. CI), uncomment this line in `BaseTest.java`:
```java
// options.addArguments("--headless=new");
```

## Excel execution report (`reports/Ditto_Execution_Report.xlsx`)

- **Execution Summary** sheet: URL, product, start/end time, pass/fail/skip
  counts, pass %, and the captured 1-Year premium amount.
- **Step-by-Step Results** sheet: every test method with step no., method
  name, description, status (color-coded PASS/FAIL/SKIP), start/end time,
  duration (ms), remarks (captured values or error message on failure), and
  a clickable **Screenshot** link.

## Screenshots (`reports/screenshots/`)

A PNG screenshot is captured automatically after **every** test method
(pass, fail, or skip) via `ScreenshotUtils` + `TestResultListener`, named
`STATUS_methodName_timestamp.png`. Each row in the Excel report's Screenshot
column links directly to its file (opens in your default image viewer when
clicked, since Excel opens `file://` hyperlinks locally). If a screenshot
couldn't be captured (e.g. driver already closed), the cell just shows `-`
instead of a broken link.

## Notes / assumptions

- Locators are used exactly as provided in the spec.
- `Next` vs `Full list → Next` branching is implemented generically in
  `DittoFlowPage.clickNextOrFullListThenNext()` and reused wherever the spec
  calls for that pattern (benefits page, Whats Not Covered section).
- All clicks fall back to a JS click if a normal WebDriver click is
  intercepted (common with animated drawers/overlays on this site).
- Age, pincode, member relation, and gender are all pulled from
  `TestData.xlsx` rather than hardcoded, so re-running with different inputs
  only requires editing the Excel file.
