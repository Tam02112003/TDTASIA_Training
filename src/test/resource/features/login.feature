Feature: Login

  Scenario: Successful login
    Given user is on the login page
    When user enters username "tamtrongtym" and password "tamheo@123"
    Then user should see the homepage
