# Ditto Health Insurance (HDFC ERGO Optima Secure) – Selenium Test Automation

## Project Overview

This project automates the **HDFC ERGO Optima Secure** health insurance purchase journey using **Selenium WebDriver**, **Java**, **TestNG**, and **Maven**.

The framework follows the **Page Object Model (POM)** design pattern and reads test data from an Excel file. After execution, it automatically generates an Excel report with the test results and screenshots.

---

## Technologies Used

* Java
* Selenium WebDriver
* TestNG
* Maven
* Apache POI (Excel)
* WebDriverManager

---

## Project Structure

```
DittoHealthInsuranceAutomation/
│
├── pom.xml
├── testdata/
│   └── TestData.xlsx
│
├── reports/
│   ├── Ditto_Execution_Report.xlsx
│   └── screenshots/
│
├── src/main/java/com/ditto/automation/
│   ├── pages/
│   │   └── DittoFlowPage.java
│   └── utils/
│       ├── ExcelDataReader.java
│       ├── ExcelReportGenerator.java
│       ├── WaitUtils.java
│       └── ...
│
└── src/test/java/com/ditto/automation/
    ├── base/
    ├── listeners/
    └── tests/
```

---

## Prerequisites

Before running the project, install:

* Java JDK 11 or above
* Maven 3.6 or above
* Google Chrome
* Internet connection

> ChromeDriver is managed automatically using WebDriverManager.

---
## Test Flow

The automation performs the following steps:

1. Launch Chrome browser.
2. Open the Ditto Health Insurance website.
3. Select **Optima Secure** policy.
4. Complete the policy information pages.
5. Select family members and gender.
6. Enter age and pincode.
7. Answer the existing policy question.
8. Calculate the premium.
9. Verify the **Buy This Policy** button.
10. Capture the premium amount.

---

## Test Data

All test data is stored in:

testdata/TestData.xlsx


The framework reads data from the **TestData** sheet.

Example fields include:

* TestCaseID
* Product
* Gender
* Age
* PinCode
* ExistingHDFCPolicy
* Browser
* Execute

You can also add optional family members such as:

* Spouse
* Father
* Mother
* Father-in-law
* Mother-in-law
* Sons
* Daughters

Only the first row with **Execute = Y** is executed.

---

## Running the Project

Open the project folder and run:

bash
mvn clean test


The framework will automatically:

1. Read the test data from Excel.
2. Launch the browser.
3. Execute the complete test flow.
4. Capture screenshots.
5. Generate the execution report.

---

## Execution Report

After every execution, a report is generated in:

reports/Ditto_Execution_Report.xlsx

The report contains:

* Execution Summary
* Pass/Fail/Skip status
* Execution time
* Captured premium amount
* Screenshot links for each test step

---

## Screenshots

Screenshots are automatically captured for every test step.

They are stored in:


reports/screenshots/

The generated Excel report contains clickable links to these screenshots.

---

## Features

* Page Object Model (POM)
* Data-driven testing using Excel
* Explicit waits
* Automatic screenshot capture
* Automatic Excel report generation
* Maven-based project
* TestNG execution
* Reusable utility classes

---

##Author

Anjali Kumari
