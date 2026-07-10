package com.ditto.automation.utils;

/*
 POJO representing one row of input test data read from testdata/TestData.xlsx
 */
public class TestDataModel {

    private String testCaseId;
    private String product;
    private String memberRelation;   // e.g. Self
    private String gender;           // e.g. Female
    private String age;              // e.g. 31
    private String pincode;          // e.g. 400001
    private String existingHdfcPolicy; // Yes / No
    private String planDuration;     // e.g. 1 Year
    private String browser;          // e.g. chrome

    // Additional family members (all optional - blank/No/0 means not included)
    private String includeSpouse;    // Yes / No
    private String spouseGender;     // Male / Female
    private int sonCount;            // 0-6
    private int daughterCount;       // 0-6
    private String includeFather;    // Yes / No
    private String includeMother;    // Yes / No
    private String includeFatherInLaw; // Yes / No
    private String includeMotherInLaw; // Yes / No
    private String coverAmount;      // one of: 5 L, 10 L, 15 L, 20 L, 25 L, 50 L, 1 Cr, 2 Cr (blank = leave default)

    // Ages for additional members - each renders its own required age field
    // once that member is selected (e.g. Spouseage, Fatherage, Son0age, ...)
    private String spouseAge;
    private String fatherAge;
    private String motherAge;
    private String fatherInLawAge;
    private String motherInLawAge;
    private String sonAge;      // applied to every son field (Son0age, Son1age)
    private String daughterAge; // applied to every daughter field (Daughter0age, Daughter1age)

    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getMemberRelation() {
        return memberRelation;
    }

    public void setMemberRelation(String memberRelation) {
        this.memberRelation = memberRelation;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getExistingHdfcPolicy() {
        return existingHdfcPolicy;
    }

    public void setExistingHdfcPolicy(String existingHdfcPolicy) {
        this.existingHdfcPolicy = existingHdfcPolicy;
    }

    public String getPlanDuration() {
        return planDuration;
    }

    public void setPlanDuration(String planDuration) {
        this.planDuration = planDuration;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getIncludeSpouse() {
        return includeSpouse;
    }

    public void setIncludeSpouse(String includeSpouse) {
        this.includeSpouse = includeSpouse;
    }

    public String getSpouseGender() {
        return spouseGender;
    }

    public void setSpouseGender(String spouseGender) {
        this.spouseGender = spouseGender;
    }

    public int getSonCount() {
        return sonCount;
    }

    public void setSonCount(int sonCount) {
        this.sonCount = sonCount;
    }

    public int getDaughterCount() {
        return daughterCount;
    }

    public void setDaughterCount(int daughterCount) {
        this.daughterCount = daughterCount;
    }

    public String getIncludeFather() {
        return includeFather;
    }

    public void setIncludeFather(String includeFather) {
        this.includeFather = includeFather;
    }

    public String getIncludeMother() {
        return includeMother;
    }

    public void setIncludeMother(String includeMother) {
        this.includeMother = includeMother;
    }

    public String getIncludeFatherInLaw() {
        return includeFatherInLaw;
    }

    public void setIncludeFatherInLaw(String includeFatherInLaw) {
        this.includeFatherInLaw = includeFatherInLaw;
    }

    public String getIncludeMotherInLaw() {
        return includeMotherInLaw;
    }

    public void setIncludeMotherInLaw(String includeMotherInLaw) {
        this.includeMotherInLaw = includeMotherInLaw;
    }

    public String getCoverAmount() {
        return coverAmount;
    }

    public void setCoverAmount(String coverAmount) {
        this.coverAmount = coverAmount;
    }

    public String getSpouseAge() {
        return spouseAge;
    }

    public void setSpouseAge(String spouseAge) {
        this.spouseAge = spouseAge;
    }

    public String getFatherAge() {
        return fatherAge;
    }

    public void setFatherAge(String fatherAge) {
        this.fatherAge = fatherAge;
    }

    public String getMotherAge() {
        return motherAge;
    }

    public void setMotherAge(String motherAge) {
        this.motherAge = motherAge;
    }

    public String getFatherInLawAge() {
        return fatherInLawAge;
    }

    public void setFatherInLawAge(String fatherInLawAge) {
        this.fatherInLawAge = fatherInLawAge;
    }

    public String getMotherInLawAge() {
        return motherInLawAge;
    }

    public void setMotherInLawAge(String motherInLawAge) {
        this.motherInLawAge = motherInLawAge;
    }

    public String getSonAge() {
        return sonAge;
    }

    public void setSonAge(String sonAge) {
        this.sonAge = sonAge;
    }

    public String getDaughterAge() {
        return daughterAge;
    }

    public void setDaughterAge(String daughterAge) {
        this.daughterAge = daughterAge;
    }

    /** true if the value is Yes/Y (case-insensitive); blank or No -> false. */
    public boolean isYes(String value) {
        return value != null && (value.equalsIgnoreCase("Yes") || value.equalsIgnoreCase("Y"));
    }

    @Override
    public String toString() {
        return "TestDataModel{" +
                "testCaseId='" + testCaseId + '\'' +
                ", product='" + product + '\'' +
                ", memberRelation='" + memberRelation + '\'' +
                ", gender='" + gender + '\'' +
                ", age='" + age + '\'' +
                ", pincode='" + pincode + '\'' +
                ", existingHdfcPolicy='" + existingHdfcPolicy + '\'' +
                ", planDuration='" + planDuration + '\'' +
                ", browser='" + browser + '\'' +
                ", includeSpouse='" + includeSpouse + '\'' +
                ", spouseGender='" + spouseGender + '\'' +
                ", sonCount=" + sonCount +
                ", daughterCount=" + daughterCount +
                ", includeFather='" + includeFather + '\'' +
                ", includeMother='" + includeMother + '\'' +
                ", includeFatherInLaw='" + includeFatherInLaw + '\'' +
                ", includeMotherInLaw='" + includeMotherInLaw + '\'' +
                ", coverAmount='" + coverAmount + '\'' +
                ", spouseAge='" + spouseAge + '\'' +
                ", fatherAge='" + fatherAge + '\'' +
                ", motherAge='" + motherAge + '\'' +
                ", fatherInLawAge='" + fatherInLawAge + '\'' +
                ", motherInLawAge='" + motherInLawAge + '\'' +
                ", sonAge='" + sonAge + '\'' +
                ", daughterAge='" + daughterAge + '\'' +
                '}';
    }
}
