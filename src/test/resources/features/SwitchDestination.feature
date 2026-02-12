Feature: Switch Destination Functionality

  Background:
    Given user navigates to the application URL
    Then Verify "Login" page is visible
    When user performs login with email "admin@default" and password "Password@123"
    And user clicks on Login button
    Then Verify "Switch Overview" page is visible

  @Browser @Branch10
  Scenario: Create a Switch Destination

    When User click on the switch configuration in side panel
    And User click on Switch Destination for the switch configuration
    Then Verify "Switch Configuration" page is visible
    When user clicks on Create button
    Then Verify "New Switch Configuration" page is visible
    And user set destination details with valid data
      | Scheme                  | MC          |
      | Name                    | Master Card |
      | Acquirer Institution ID | 8596125555  |
      | Forward ID              | 859642145   |
      | Payment Facilitator ID  | 74589632    |
      | Group Sign On           | 547896321   |
    When User click next button in destination tab
#    When User click on add button in transaction supported tab
#    And User set transaction supported details in new switch configuration
#      | Transaction Type | Transaction Channel | Processing Code | MTI  | Transaction Expiry |
#      | AUTH             | PG                  | 00              | 0100 | 15                 |


