package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import utils.BaseActions;
import utils.LoginHelper;

import java.time.Duration;
import java.util.List;

public class PasswordUpdatePage {

    private final BaseActions baseActions;
    private final boolean ios;
    private final WebDriverWait passwordUpdateWait;

    // The iOS web form exposes two unnamed secure fields, in form order.
    @iOSXCUITFindBy(className = "XCUIElementTypeSecureTextField")
    private List<WebElement> iosPasswordInputs;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND name == 'Bitti'")
    private WebElement keyboardDoneButton;

    // -------------------- PASSWORD UPDATE FORM --------------------

    @AndroidFindBy(xpath = "//android.view.View[@text='Yeni şifre']/preceding-sibling::android.widget.EditText")
    private WebElement newPasswordInput;

    @AndroidFindBy(xpath = "//android.view.View[@text='Yeni şifre tekrar']/preceding-sibling::android.widget.EditText")
    private WebElement repeatPasswordInput;

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND name == 'KAYDET'")
    @AndroidFindBy(xpath = "//android.widget.Button[@text='KAYDET']")
    private WebElement savePasswordButton;

    // -------------------- POST-UPDATE NAVIGATION --------------------

    @iOSXCUITFindBy(iOSNsPredicate = "type == 'XCUIElementTypeButton' AND name == 'GİRİŞ YAP'")
    @AndroidFindBy(accessibility = "navigate_login_button")
    private WebElement navigateLoginButton;

    // -------------------- SUCCESS INDICATOR --------------------


    @iOSXCUITFindBy(accessibility = "Yeni Şifre Başarıyla Oluşturuldu")
    @AndroidFindBy(accessibility = "password_update_success_label")
    private WebElement passwordUpdateSuccessLabel;

    // -------------------- CONSTRUCTOR --------------------

    public PasswordUpdatePage(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions = new BaseActions(driver);
        this.ios = "iOS".equalsIgnoreCase(String.valueOf(driver.getCapabilities().getCapability("platformName")));
        this.passwordUpdateWait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // -------------------- PUBLIC ACTIONS --------------------

    /**
     * Enters the new password into both the "new password" and "confirm password"
     * fields, then taps the Save button to submit.
     *
     * @param password the new password to set
     */
    public void changeThePasswordAndSubmit(String password) {
        if (ios) {
            baseActions.waitForVisibility(savePasswordButton);
            Assert.assertEquals(iosPasswordInputs.size(), 2, "Expected new and repeat password fields in the iOS form");
            baseActions.clearAndSend(iosPasswordInputs.get(0), password);
            baseActions.click(keyboardDoneButton);
            baseActions.waitForClickable(iosPasswordInputs.get(1));
            baseActions.clearAndSend(iosPasswordInputs.get(1), password);
            baseActions.click(keyboardDoneButton);
        } else {
            baseActions.clearAndSend(newPasswordInput, password);
            baseActions.clearAndSend(repeatPasswordInput, password);
        }
        baseActions.click(savePasswordButton);
    }

    /**
     * Taps the button that navigates back to the Login screen after
     * a successful password update.
     */
    public void navigateToLoginPage() {
        if (ios) {
            passwordUpdateWait.until(ExpectedConditions.visibilityOf(passwordUpdateSuccessLabel));
        }
        baseActions.click(navigateLoginButton);
    }
}
