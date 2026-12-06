package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.BaseActions;

import java.time.Duration;

public class TicketInquiryPage {

    private final BaseActions baseActions;
    private final AppiumDriver driver;
    private final boolean android;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND name == 'Return'")
    private WebElement keyboardReturnButton;

    // -------------------- NAVIGATION ELEMENTS --------------------

    @iOSXCUITFindBy(accessibility = "Kontrolör")
    @AndroidFindBy(accessibility = "Kontrolör")
    private WebElement resultsTab;

    @iOSXCUITFindBy(accessibility = "enter_code_manually_button")
    @AndroidFindBy(accessibility = "Enter code manually")
    private WebElement lotteriesButton;

    // -------------------- TICKET INQUIRY ELEMENTS --------------------

    @iOSXCUITFindBy(accessibility = "receipt_code_input")
    @AndroidFindBy(xpath = "//android.widget.EditText[@hint='Seri numarasını gir, kazancını öğren']")
    private WebElement ticketSerialInput;

    @iOSXCUITFindBy(accessibility = "verify_button")
    @AndroidFindBy(xpath = "//android.widget.Button[@text='SORGULA']")
    private WebElement queryTicketButton;

    // -------------------- RESULT ELEMENTS --------------------

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeStaticText' AND name == 'body_container' AND label == 'KAZANILAN İKRAMİYE'")
    @AndroidFindBy(xpath = "//android.widget.TextView[@text='KAZANILAN İKRAMİYE']")
    private WebElement winningTicketLabel;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeStaticText' AND name == 'body_container' AND label == 'Bu bilete ikramiye isabet etmedi.'")
    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Bu bilete ikramiye isabet etmedi']")
    private WebElement losingTicketLabel;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeStaticText' AND name == 'errorView' AND label == 'Bu makbuz kodu için veri bulunmuyor'")
    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='tr.sisal.millipiyango.test:id/tvDialogInfo' and @text='Bu makbuz kodu için veri bulunmuyor']")
    private WebElement invalidTicketLabel;

    // -------------------- CONSTRUCTOR --------------------

    public TicketInquiryPage(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions = new BaseActions(driver);
        this.driver = driver;
        this.android = "Android".equalsIgnoreCase(String.valueOf(driver.getCapabilities().getCapability("platformName")));
    }

    // -------------------- PAGE ACTIONS --------------------

    /**
     * Opens the ticket checker from the home screen, then selects manual serial entry.
     * Camera permission must already be granted on Android.
     */
    public void navigateToLotteryResults() {
        baseActions.click(resultsTab);
        baseActions.click(lotteriesButton);
    }

    /**
     * Enters the given serial number into the ticket inquiry field
     * and taps the query button to submit.
     *
     * @param serialNumber the ticket serial number to look up
     */
    public void inquireTicket(String serialNumber) {
        baseActions.clearAndSend(ticketSerialInput, serialNumber);
        if (!android && !driver.findElements(AppiumBy.className("XCUIElementTypeKeyboard")).isEmpty()) {
            baseActions.click(keyboardReturnButton);
        }
        baseActions.click(queryTicketButton);
    }

    /**
     * Verifies the correct result state is displayed based on the expected status text.
     * Supported values: "Kazandın!", "Kazanamadın!", "Geçersiz bilet!"
     *
     * @param statusText the expected ticket result status
     */
    public void checkTicketDetail(String statusText) {
        switch (statusText) {
            case "Kazandın!" -> {
                baseActions.waitForVisibility(winningTicketLabel);
                Assert.assertTrue(
                        baseActions.isDisplayed(winningTicketLabel),
                        "The details of the winning ticket were not displayed"
                );
            }
            case "Kazanamadın!" -> {
                baseActions.waitForVisibility(losingTicketLabel);
                Assert.assertTrue(
                        baseActions.isDisplayed(losingTicketLabel),
                        "Details of the losing ticket were not displayed"
                );
            }
            case "Geçersiz bilet!" -> {
                baseActions.waitForVisibility(invalidTicketLabel);
                Assert.assertTrue(
                        baseActions.isDisplayed(invalidTicketLabel),
                        "Details of the invalid ticket were not displayed"
                );
            }
            default -> throw new IllegalArgumentException(
                    "Unrecognised ticket status text: \"" + statusText + "\". " +
                    "Expected one of: Kazandın!, Kazanamadın!, Geçersiz bilet!"
            );
        }
    }
}
