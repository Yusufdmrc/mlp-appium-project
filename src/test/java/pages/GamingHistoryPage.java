package pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import utils.BaseActions;

import java.time.Duration;
import java.util.List;

public class GamingHistoryPage {
    private final BaseActions baseActions;
    private final AppiumDriver driver;

    // Android locators captured from the connected test device.
    // iOS annotations require a connected iPhone and are intentionally not inferred.
    // -------------------- NAVIGATION / GAME FILTERS --------------------

    @AndroidFindBy(accessibility = "Biletlerim")
    private WebElement gamingHistoryTab;

    @AndroidFindBy(accessibility = "TÜM ÇEKİLİŞLER")
    private WebElement allGamesFilter;

    @AndroidFindBy(accessibility = "MİLLİ PİYANGO")
    private WebElement milliPiyangoFilter;

    @AndroidFindBy(accessibility = "SAYISAL LOTO")
    private WebElement sayisalLotoFilter;

    @AndroidFindBy(accessibility = "SÜPER LOTO")
    private WebElement superLotoFilter;

    @AndroidFindBy(accessibility = "ŞANS TOPU")
    private WebElement sansTopuFilter;

    @AndroidFindBy(accessibility = "ON NUMARA")
    private WebElement onNumaraFilter;

    @AndroidFindBy(accessibility = "HIZLI ON NUMARA")
    private WebElement hizliOnNumaraFilter;

    // -------------------- STATUS FILTERS --------------------

    @AndroidFindBy(accessibility = "Filtre Tümü")
    private WebElement allStatusesFilter;

    @AndroidFindBy(accessibility = "Filtre Çekiliş Bekleyen")
    private WebElement waitingForDrawFilter;

    @AndroidFindBy(accessibility = "Filtre Çekiliş Sonuçları Bekleyen")
    private WebElement waitingForResultsFilter;

    @AndroidFindBy(accessibility = "Filtre Kazanan")
    private WebElement winningFilter;

    @AndroidFindBy(accessibility = "Filtre Kaybeden")
    private WebElement losingFilter;

    // -------------------- DATE RANGE --------------------

    // The selected range changes both text and content-desc; anchor to the fixed label.
    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Tarih Aralığı']/following-sibling::android.widget.TextView")
    private WebElement dateRangeButton;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Bugün']")
    private WebElement todayDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 3 gün']")
    private WebElement lastThreeDaysDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 7 gün']")
    private WebElement lastSevenDaysDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 15 gün']")
    private WebElement lastFifteenDaysDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 30 gün']")
    private WebElement lastThirtyDaysDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 2 ay']")
    private WebElement lastTwoMonthsDateRange;

    @AndroidFindBy(xpath = "//android.widget.TextView[@resource-id='android:id/text1' and @text='Son 3 ay']")
    private WebElement lastThreeMonthsDateRange;

    // -------------------- TICKET LIST / DETAILS --------------------

    @AndroidFindBy(accessibility = "Detay")
    private List<WebElement> ticketDetailButtons;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Bilet Detayları']")
    private WebElement ticketDetailTitle;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Kazanamadın']")
    private WebElement losingTicketStatus;

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='Detaylar']")
    private WebElement ticketDetailsSection;

    public GamingHistoryPage(AppiumDriver driver) {
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
        this.baseActions = new BaseActions(driver);
        this.driver = driver;
    }

    public void navigateToGamingHistory() {
        baseActions.click(gamingHistoryTab);
    }

    public void filterByGame(String game) {
        WebElement filter = switch (normalize(game)) {
            case "tum cekilisler", "tum oyunlar" -> allGamesFilter;
            case "milli piyango" -> milliPiyangoFilter;
            case "sayisal loto" -> sayisalLotoFilter;
            case "super loto" -> superLotoFilter;
            case "sans topu" -> sansTopuFilter;
            case "on numara" -> onNumaraFilter;
            case "hizli on numara" -> hizliOnNumaraFilter;
            default -> throw new IllegalArgumentException("Unsupported game filter: " + game);
        };
        baseActions.click(filter);
    }

    public void filterByStatus(String status) {
        WebElement filter = switch (normalize(status)) {
            case "tumunu", "tumu", "tum" -> allStatusesFilter;
            case "cekilis bekleyen" -> waitingForDrawFilter;
            case "cekilis sonuclari bekleyen" -> waitingForResultsFilter;
            case "kazanan" -> winningFilter;
            case "kaybeden" -> losingFilter;
            default -> throw new IllegalArgumentException("Unsupported ticket status filter: " + status);
        };
        baseActions.click(filter);
    }

    public void filterByDateRange(String dateRange) {
        String option = switch (normalize(dateRange)) {
            case "bugun" -> "Bugün";
            case "3 gun", "son 3 gun" -> "Son 3 gün";
            case "7 gun", "son 7 gun" -> "Son 7 gün";
            case "15 gun", "son 15 gun" -> "Son 15 gün";
            case "30 gun", "son 30 gun" -> "Son 30 gün";
            case "2 ay", "son 2 ay" -> "Son 2 ay";
            case "3 ay", "son 3 ay" -> "Son 3 ay";
            default -> throw new IllegalArgumentException("Unsupported date range: " + dateRange);
        };
        baseActions.click(dateRangeButton);
        baseActions.click(dateRangeOption(option));
    }

    public void openFirstTicketDetails() {
        if (ticketDetailButtons.isEmpty()) {
            throw new AssertionError("No ticket detail buttons are available for the selected filters");
        }
        baseActions.click(ticketDetailButtons.get(0));
        baseActions.waitForVisibility(ticketDetailTitle);
    }

    public void verifyTicketDetailMessage(String expectedMessage, String selectedStatus) {
        baseActions.waitForVisibility(ticketDetailTitle);
        boolean messageVisible = baseActions.isDisplayed(By.xpath(
                "//*[contains(@text, '" + xpathLiteral(expectedMessage) + "')]"));
        Assert.assertTrue(messageVisible,
                "Ticket detail message was not visible for status '" + selectedStatus +
                        "'. Expected text: " + expectedMessage);
    }

    public void verifyGameFilterSelected(String drawName) {
        String label = switch (normalize(drawName)) {
            case "sayisal loto" -> "SAYISAL LOTO";
            case "super loto" -> "SÜPER LOTO";
            case "sans topu" -> "ŞANS TOPU";
            case "on numara" -> "ON NUMARA";
            case "hizli on numara" -> "HIZLI ON NUMARA";
            case "milli piyango" -> "MİLLİ PİYANGO";
            default -> throw new IllegalArgumentException("Unsupported game filter: " + drawName);
        };
        WebElement selectedFilter = driver.findElement(AppiumBy.accessibilityId(label));
        String selected = selectedFilter.getAttribute("selected");
        String checked = selectedFilter.getAttribute("checked");
        Assert.assertTrue("true".equalsIgnoreCase(selected) || "true".equalsIgnoreCase(checked),
                "Expected game filter to be selected: " + label);
    }

    private WebElement dateRangeOption(String option) {
        return switch (option) {
            case "Bugün" -> todayDateRange;
            case "Son 3 gün" -> lastThreeDaysDateRange;
            case "Son 7 gün" -> lastSevenDaysDateRange;
            case "Son 15 gün" -> lastFifteenDaysDateRange;
            case "Son 30 gün" -> lastThirtyDaysDateRange;
            case "Son 2 ay" -> lastTwoMonthsDateRange;
            case "Son 3 ay" -> lastThreeMonthsDateRange;
            default -> throw new IllegalArgumentException("Unsupported date option: " + option);
        };
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(java.util.Locale.forLanguageTag("tr"))
                .replace('ı', 'i').replace('ş', 's').replace('ü', 'u')
                .replace('ö', 'o').replace('ç', 'c').replace('ğ', 'g');
    }

    private String xpathLiteral(String value) {
        return value.replace("'", "\'");
    }
}
