package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.BaseActions;
import utils.LoginHelper;

import java.time.Duration;

public class PasswordUpdatePage {

    private final BaseActions baseActions;

    // -------------------- PASSWORD UPDATE FORM --------------------

    @iOSXCUITFindBy(accessibility = "new_password_input")
    @AndroidFindBy(xpath = "//android.view.View[@text='Yeni şifre']/preceding-sibling::android.widget.EditText")
    private WebElement newPasswordInput;

    @iOSXCUITFindBy(accessibility = "repeat_password_input")
    @AndroidFindBy(xpath = "//android.view.View[@text='Yeni şifre tekrar']/preceding-sibling::android.widget.EditText")
    private WebElement repeatPasswordInput;

    @iOSXCUITFindBy(accessibility = "save_password_button")
    @AndroidFindBy(xpath = "//android.widget.Button[@text='KAYDET']")
    private WebElement savePasswordButton;

    // -------------------- POST-UPDATE NAVIGATION --------------------

    // TODO: Verify after an authorized password change; inspection stopped before saving.
    @iOSXCUITFindBy(accessibility = "navigate_login_button")
    @AndroidFindBy(accessibility = "navigate_login_button")
    private WebElement navigateLoginButton;

    // -------------------- SUCCESS INDICATOR --------------------

    // TODO: Verify after an authorized password change; the success screen was not opened.
    @iOSXCUITFindBy(accessibility = "password_update_success_label")
    @AndroidFindBy(accessibility = "password_update_success_label")
    private WebElement passwordUpdateSuccessLabel;

    // -------------------- CONSTRUCTOR --------------------

    public PasswordUpdatePage(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions = new BaseActions(driver);
    }

    // -------------------- PUBLIC ACTIONS --------------------

    /**
     * Enters the new password into both the "new password" and "confirm password"
     * fields, then taps the Save button to submit.
     *
     * @param password the new password to set
     */
    public void changeThePasswordAndSubmit(String password) {
        baseActions.clearAndSend(newPasswordInput, password);
        baseActions.clearAndSend(repeatPasswordInput, password);
        baseActions.click(savePasswordButton);
    }

    /**
     * Taps the button that navigates back to the Login screen after
     * a successful password update.
     */
    public void navigateToLoginPage() {
        baseActions.click(navigateLoginButton);
    }
}
