package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import utils.AndroidActions;
import utils.BaseActions;
import utils.IOSActions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.List;

import java.time.Duration;
import java.util.Locale;
import org.testng.Assert;

public class DrawResultsPage {
    private static final By GAME_FILTER_STRIP = By.xpath(
            "//android.view.View[@scrollable='true' and not(descendant::*[@scrollable='true'])]");
    private static final By IOS_GAME_FILTER_STRIP = By.xpath(
            "//XCUIElementTypeScrollView[.//XCUIElementTypeButton[@name='game_category_all'] and not(.//XCUIElementTypeScrollView)]");

    private final BaseActions baseActions;
    private final AppiumDriver driver;
    private final boolean android;
    private String selectedGame;

    public DrawResultsPage(AppiumDriver driver){
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions= new BaseActions(driver);
        this.driver = driver;
        this.android = "Android".equalsIgnoreCase(String.valueOf(driver.getCapabilities().getCapability("platformName")));
    }

    @iOSXCUITFindBy(accessibility = "Çekilişler")
    @AndroidFindBy(accessibility = "Çekilişler")
    private WebElement drawResultPage;

    // iOS identifiers captured from the connected iPhone (test app 1.9.9).
    @iOSXCUITFindBy(accessibility = "game_category_sayisalloto")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Sayısal Loto']")
    private WebElement sayisalLotoFilter;

    @iOSXCUITFindBy(accessibility = "game_category_superloto")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Süper Loto']")
    private WebElement superLotoFilter;

    @iOSXCUITFindBy(accessibility = "game_category_millipiyango")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Milli Piyango']")
    private WebElement milliPiyangoFilter;

    @iOSXCUITFindBy(accessibility = "game_category_sanstopu")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Şans Topu']")
    private WebElement sansTopuFilter;

    @iOSXCUITFindBy(accessibility = "game_category_onnumara")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='On Numara']")
    private WebElement onNumaraFilter;

    @iOSXCUITFindBy(accessibility = "game_category_hizlionnumara")
    @AndroidFindBy(xpath = "//android.widget.ImageView[@content-desc='Hızlı On Numara']")
    private WebElement hizliOnNumaraFilter;

    @iOSXCUITFindBy(accessibility = "game_category_all")
    @AndroidFindBy(accessibility = "Tüm Oyunlar")
    private WebElement allGamesFilter;


    public void navigateToDrawResults() {
        baseActions.click(drawResultPage);
    }

    public void filterByGame(String game) {
        WebElement filterElement;
        String description;
        switch (game.toLowerCase(Locale.ROOT)){
            case "sayısal loto", "sayisal loto":
                filterElement = sayisalLotoFilter;
                description = "Sayısal Loto";
                break;
            case "süper loto", "super loto":
                filterElement = superLotoFilter;
                description = "Süper Loto";
                break;
            case "milli piyango":
                filterElement = milliPiyangoFilter;
                description = "Milli Piyango";
                break;
            case "şans topu", "sans topu":
                filterElement = sansTopuFilter;
                description = "Şans Topu";
                break;
            case "on numara":
                filterElement = onNumaraFilter;
                description = "On Numara";
                break;
            case "hızlı on numara":
                filterElement = hizliOnNumaraFilter;
                description = "Hızlı On Numara";
                break;
            case "tüm oyunlar", "tum oyunlar":
                filterElement = allGamesFilter;
                description = "Tüm Oyunlar";
                break;
            default:
                throw new IllegalArgumentException("Invalid game: " + game);
        }
        // Selecting a game applies the filter immediately; there is no separate apply button.
        if (android) {
            String elementClass = description.equals("Tüm Oyunlar") ? "android.view.View" : "android.widget.ImageView";
            AndroidActions.scrollHorizontallyToElement(driver, GAME_FILTER_STRIP,
                    By.xpath("//" + elementClass + "[@content-desc='" + description + "']"));
        } else {
            IOSActions.scrollHorizontallyToElement(driver, IOS_GAME_FILTER_STRIP, filterElement);
        }
        baseActions.click(filterElement);
        selectedGame = description;
    }

    public void verifyResultsBelongToGame(String expectedGame) {
        String canonicalExpected = switch (expectedGame.trim().toLowerCase(Locale.ROOT)) {
            case "sayısal loto", "sayisal loto" -> "Sayısal Loto";
            case "süper loto", "super loto" -> "Süper Loto";
            case "milli piyango" -> "Milli Piyango";
            case "şans topu", "sans topu" -> "Şans Topu";
            case "on numara" -> "On Numara";
            case "hızlı on numara" -> "Hızlı On Numara";
            case "tüm oyunlar", "tum oyunlar" -> "Tüm Oyunlar";
            default -> throw new IllegalArgumentException("Invalid expected game: " + expectedGame);
        };
        if (selectedGame == null || !selectedGame.equals(canonicalExpected)) {
            throw new AssertionError("Selected draw filter does not match expected game: " + expectedGame);
        }
        if (!android) {
            String expectedLogo = switch (canonicalExpected) {
                case "Sayısal Loto" -> "logo_sayisalloto_horizontal";
                case "Süper Loto" -> "logo_superloto_horizontal";
                case "Milli Piyango" -> "logo_millipiyango_horizontal";
                case "Şans Topu" -> "logo_sansTopu_horizontal";
                case "On Numara" -> "logo_onNumara_horizontal";
                case "Hızlı On Numara" -> "logo_hizliOnNumara_horizontal";
                default -> "";
            };
            new WebDriverWait(driver, Duration.ofSeconds(10)).withMessage(
                    "Expected iOS draw results for " + expectedGame).until(ignored -> {
                List<WebElement> logos = driver.findElements(By.xpath(
                        "//XCUIElementTypeImage[@name='drawList']"));
                return !logos.isEmpty() && (expectedLogo.isEmpty() || logos.stream()
                        .allMatch(logo -> expectedLogo.equals(logo.getAttribute("label"))));
            });
            return;
        }
        WebElement selectedFilter = switch (selectedGame) {
            case "Sayısal Loto" -> sayisalLotoFilter;
            case "Süper Loto" -> superLotoFilter;
            case "Milli Piyango" -> milliPiyangoFilter;
            case "Şans Topu" -> sansTopuFilter;
            case "On Numara" -> onNumaraFilter;
            case "Hızlı On Numara" -> hizliOnNumaraFilter;
            case "Tüm Oyunlar" -> allGamesFilter;
            default -> throw new IllegalStateException("Unsupported selected game: " + selectedGame);
        };
        String selected = baseActions.getAttribute(selectedFilter, "selected");
        String checked = baseActions.getAttribute(selectedFilter, "checked");
        Assert.assertTrue(
                "true".equalsIgnoreCase(selected) || "true".equalsIgnoreCase(checked),
                "Expected filter to be selected for " + expectedGame +
                        " (selected=" + selected + ", checked=" + checked + ")"
        );
    }

}
