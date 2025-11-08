package unit.tdtasia.demo.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginStep {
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
