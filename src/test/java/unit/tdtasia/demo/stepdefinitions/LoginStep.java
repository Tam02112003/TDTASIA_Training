package unit.tdtasia.demo.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginStep {
    //TODO: Write login step in login page require: go to login page, write username: tamtrongtym, password: tamheo@123 if success this will go to home page else print error message


    @Given("user is on the login page")
    public void user_is_on_the_login_page() {
        System.out.println("User is on login page");
    }

    @When("user enters username {string} and password {string}")
    public void user_enters_username_and_password(String username, String password) {
        System.out.println("User enters username: " + username + " and password: " + password);
    }

    @Then("user should see the homepage")
    public void user_should_see_the_homepage() {
        System.out.println("User should see the homepage");
    }


}
