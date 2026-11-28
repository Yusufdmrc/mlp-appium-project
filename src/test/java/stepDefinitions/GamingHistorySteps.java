package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.GamingHistoryPage;
import utils.DriverFactory;

public class GamingHistorySteps {

    private GamingHistoryPage gamingHistoryPage;

    private GamingHistoryPage gamingHistoryPage() {
        if (gamingHistoryPage == null) {
            gamingHistoryPage = new GamingHistoryPage(DriverFactory.getDriver());
        }
        return gamingHistoryPage;
    }

    @Given("User navigates to the Gaming History page")
    public void userNavigatesToTheGamingHistoryPage() {
        gamingHistoryPage().navigateToGamingHistory();
    }

    @When("The user filters by selecting the {string} {string} and {string}")
    public void theUserFiltersBySelectingTheAnd(String game, String status, String dateRange) {
        gamingHistoryPage().filterByGame(game);
        gamingHistoryPage().filterByStatus(status);
        gamingHistoryPage().filterByDateRange(dateRange);
    }

    @When("User clicks to the detail button")
    public void userClicksToTheDetailButton() {
        gamingHistoryPage().openFirstTicketDetails();
    }

    @Then("The user verifies the ticket detail {string} according to the selected  {string}")
    public void theUserVerifiesTheTicketDetailAccordingToTheSelected(String message, String status) {
        gamingHistoryPage().verifyTicketDetailMessage(message, status);
    }

    @When("The user filters by selecting the {string}")
    public void theUserFiltersBySelectingThe(String game) {
        gamingHistoryPage().filterByGame(game);
    }

    @Then("User confirms successful filtering of game {string}")
    public void userConfirmsSuccessfulFilteringOfGame(String drawName) {
        gamingHistoryPage().verifyGameFilterSelected(drawName);
    }
}
