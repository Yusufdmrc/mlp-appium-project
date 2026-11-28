package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import utils.AndroidActions;
import utils.BaseActions;

import java.time.Duration;

public class HomePage {

    private static final By GAME_TAB_STRIP = By.xpath(
            "//androidx.recyclerview.widget.RecyclerView[android.widget.FrameLayout[contains(@content-desc,' Tab')]]");

    private final BaseActions baseActions;
    private final boolean android;
    private final AppiumDriver driver;

    // -------------------- BOTTOM NAVIGATION / HOME --------------------

    @iOSXCUITFindBy(accessibility = "sayisal_loto_home")
    @AndroidFindBy(accessibility = "Sayısal Loto Tab")
    private WebElement sayisalLotoHomeButton;

    @iOSXCUITFindBy(accessibility = "super_loto_home")
    @AndroidFindBy(accessibility = "Süper Loto Tab")
    private WebElement superLotoHomeButton;

    @iOSXCUITFindBy(accessibility = "sans_topu_home")
    @AndroidFindBy(accessibility = "Şans Topu Tab")
    private WebElement sansTopuHomeButton;

    @iOSXCUITFindBy(accessibility = "on_numara_home")
    @AndroidFindBy(accessibility = "On Numara Tab")
    private WebElement onNumaraHomeButton;

    // -------------------- CONSTRUCTOR --------------------

    public HomePage(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions = new BaseActions(driver);
        this.driver = driver;
        this.android = "Android".equalsIgnoreCase(String.valueOf(driver.getCapabilities().getCapability("platformName")));
    }

    // -------------------- PAGE ACTIONS --------------------

    /**
     * Navigates to the given lottery game page from the home screen.
     * Supported game names: "Sayisal Loto", "Super Loto", "Sans Topu", "On Numara"
     *
     * @param gameName display name of the game to navigate to
     */
    public void navigateToLotteryGame(String gameName) {
        WebElement target = resolveGameButton(gameName);
        if (android) {
            AndroidActions.scrollHorizontallyToElement(driver, GAME_TAB_STRIP,
                    AppiumBy.accessibilityId(resolveGameName(gameName) + " Tab"));
        }
        baseActions.click(target);
        if (android) {
            baseActions.click(AppiumBy.accessibilityId(resolveGameName(gameName) + " Banner"));
        }
    }

    private String resolveGameName(String gameName) {
        return switch (gameName) {
            case "Sayisal Loto" -> "Sayısal Loto";
            case "Super Loto" -> "Süper Loto";
            case "Sans Topu" -> "Şans Topu";
            case "On Numara" -> "On Numara";
            default -> throw new IllegalArgumentException("Unsupported game name: " + gameName);
        };
    }

    private WebElement resolveGameButton(String gameName) {
        switch (gameName) {
            case "Sayisal Loto" -> { return sayisalLotoHomeButton; }
            case "Super Loto"   -> { return superLotoHomeButton; }
            case "Sans Topu"    -> { return sansTopuHomeButton; }
            case "On Numara"    -> { return onNumaraHomeButton; }
            default -> throw new IllegalArgumentException(
                    "Unsupported game name: \"" + gameName + "\". " +
                    "Expected one of: Sayisal Loto, Super Loto, Sans Topu, On Numara"
            );
        }
    }
}
