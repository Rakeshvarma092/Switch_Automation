@Login @Regression
Feature: Login Functionality

  # ==================== LOGIN PAGE VERIFICATION ====================

  @Browser @Branch0
  Scenario: Verify Login page is displayed correctly

    Given user navigates to the application URL
    Then Verify "Login" page is visible

  # ==================== VALID LOGIN SCENARIOS ====================

  @Browser @Branch1
  Scenario: Verify successful login with valid credentials

    Given user navigates to the application URL
    Then Verify "Login" page is visible
    When user enters Email ID as "admin@default"
    And user enters Password as "Password@123"
    And user clicks on Login button
    Then user should be navigated to the dashboard
    And user should see the header name as "SWITCH OVERVIEW"

  @Browser @Branch2
  Scenario: Verify login using combined login method

    Given user navigates to the application URL
    Then Verify "Login" page is visible
    When user performs login with email "admin@default" and password "Password@123"
    And user clicks on Login button
    Then user should see the header name displayed on the dashboard

  # ==================== DATA DRIVEN LOGIN ====================

  @Browser @Branch3
  Scenario Outline: Verify login with multiple valid credentials

    When user enters Email ID as "<emailID>"
    And user enters Password as "<password>"
    And user clicks on Login button
    Then user should be navigated to the dashboard
    And user should see the header name as "SWITCH OVERVIEW"

    Examples:
      | emailID                | password     |
      | admin@default          | Password@123 |
      | testuser@example.com   | Password@123 |
      | supervisor@example.com | Super@123    |

  # ==================== INVALID LOGIN SCENARIOS ====================
#
#  @Regression @InvalidLogin
#  Scenario: Verify login with invalid email
#    When user enters Email ID as "invalid@example.com"
#    And user enters Password as "Password@123"
#    And user clicks on Login button
#    Then user should see an error message
#    And user should remain on the Login page
#
#  @Regression @InvalidLogin
#  Scenario: Verify login with invalid password
#    When user enters Email ID as "testuser@example.com"
#    And user enters Password as "WrongPassword"
#    And user clicks on Login button
#    Then user should see an error message
#    And user should remain on the Login page
#
#  @Regression @InvalidLogin
#  Scenario: Verify login with empty credentials
#    When user clicks on Login button without entering credentials
#    Then user should see validation error messages
#    And user should remain on the Login page
#
  @Browser @Branch7
  Scenario Outline: Verify login with invalid credentials combinations

    When user enters Email ID as "<emailID>"
    And user enters Password as "<password>"
    And user clicks on Login button
#    Then user should see an error message "<errorMessage>"

    Examples:
      | emailID              | password     | errorMessage             |
      | invalid@test.com     | Password@123 | Invalid credentials      |
      | testuser@example.com | wrongpass    | Invalid credentials      |
      |                      | Password@123 | Email is required        |
      | testuser@example.com |              | Password is required     |
      |                      |              | Please enter credentials |

#  # ==================== FIELD VALIDATION SCENARIOS ====================
#
#  @Regression @FieldValidation
#  Scenario: Verify Email ID field accepts valid email format
#    When user enters Email ID as "valid.email@domain.com"
#    Then the Email ID field should accept the input
#
#  @Regression @FieldValidation
#  Scenario: Verify Password field masks the input
#    When user enters Password as "Password@123"
#    Then the Password field should mask the input
#
#  # ==================== END TO END SCENARIO ====================
#
#  @E2E @Smoke
#  Scenario: End to End Login verification
#    Given user verifies the Login page is loaded successfully
#    When user enters valid credentials
#      | emailID  | testuser@example.com |
#      | password | Password@123         |
#    And user clicks on Login button
#    Then user should be navigated to the dashboard
#    And user should see the header name as "SWITCH OVERVIEW"
#    And user verifies successful login