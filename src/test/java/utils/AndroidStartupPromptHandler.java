package utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Handles the first-run consent and runtime permission prompts shown on Android. */
public final class AndroidStartupPromptHandler {
    private static final int MAX_PROMPTS = 2;
    private static final Duration PROMPT_WAIT = Duration.ofSeconds(2);
    private static final By SDK_CONSENT_TITLE = By.xpath(
            "//*[@text='Milli Piyango Online olarak gizliliğinize önem veriyoruz.']"
    );
    private static final By CLOSE_CONSENT_BUTTON = AppiumBy.accessibilityId("Kapat");
    private static final By WELCOME_ONBOARDING_TITLE = By.xpath("//*[@text='Uygulamasına hoş geldin']");
    private static final By CLOSE_WELCOME_ONBOARDING_BUTTON = AppiumBy.accessibilityId("Close");
    private static final List<By> ALLOW_BUTTON_LOCATORS = List.of(
            By.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button"),
            By.id("com.google.android.permissioncontroller:id/permission_allow_foreground_only_button"),
            By.id("com.android.permissioncontroller:id/permission_allow_one_time_button"),
            By.id("com.google.android.permissioncontroller:id/permission_allow_one_time_button"),
            By.id("com.android.permissioncontroller:id/permission_allow_button"),
            By.id("com.google.android.permissioncontroller:id/permission_allow_button"),
            By.id("com.android.packageinstaller:id/permission_allow_button")
    );

    private AndroidStartupPromptHandler() {
    }

    public static void handleStartupPrompts(AppiumDriver driver) {
        Duration implicitWait = Duration.ofSeconds(ConfigReader.getInt("implicitWait"));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);

        try {
            dismissSdkConsent(driver);
            dismissWelcomeOnboarding(driver);

            for (int prompt = 0; prompt < MAX_PROMPTS; prompt++) {
                WebElement allowButton = findAllowButton(driver);
                if (allowButton == null) {
                    return;
                }

                try {
                    allowButton.click();
                    System.out.println("Android startup permission prompt accepted (" + (prompt + 1) + "/" + MAX_PROMPTS + ").");
                } catch (StaleElementReferenceException ignored) {
                    // The system may have dismissed the prompt between locating and clicking it.
                }
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(implicitWait);
        }
    }

    private static void dismissWelcomeOnboarding(AppiumDriver driver) {
        try {
            WebElement onboardingTitle = new WebDriverWait(driver, PROMPT_WAIT).until(activeDriver -> {
                List<WebElement> titles = activeDriver.findElements(WELCOME_ONBOARDING_TITLE);
                return titles.isEmpty() ? null : titles.get(0);
            });
            if (!onboardingTitle.isDisplayed()) {
                return;
            }

            List<WebElement> closeButtons = driver.findElements(CLOSE_WELCOME_ONBOARDING_BUTTON);
            if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed() && closeButtons.get(0).isEnabled()) {
                closeButtons.get(0).click();
                System.out.println("Android first-run onboarding dismissed.");
            }
        } catch (TimeoutException ignored) {
            // The first-run onboarding screen is not shown on this run.
        }
    }

    private static void dismissSdkConsent(AppiumDriver driver) {
        try {
            WebElement consentTitle = new WebDriverWait(driver, PROMPT_WAIT).until(activeDriver -> {
                List<WebElement> titles = activeDriver.findElements(SDK_CONSENT_TITLE);
                return titles.isEmpty() ? null : titles.get(0);
            });
            if (!consentTitle.isDisplayed()) {
                return;
            }

            List<WebElement> closeButtons = driver.findElements(CLOSE_CONSENT_BUTTON);
            if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed() && closeButtons.get(0).isEnabled()) {
                closeButtons.get(0).click();
                System.out.println("Android SDK consent prompt closed; required SDKs only remain enabled.");
            }
        } catch (TimeoutException ignored) {
            // The app's SDK consent prompt is not shown on this run.
        }
    }

    private static WebElement findAllowButton(AppiumDriver driver) {
        try {
            return new WebDriverWait(driver, PROMPT_WAIT).until(activeDriver -> {
                for (By locator : ALLOW_BUTTON_LOCATORS) {
                    for (WebElement element : activeDriver.findElements(locator)) {
                        try {
                            if (element.isDisplayed() && element.isEnabled()) {
                                return element;
                            }
                        } catch (StaleElementReferenceException ignored) {
                            // Continue checking the remaining known system permission buttons.
                        }
                    }
                }
                return null;
            });
        } catch (TimeoutException ignored) {
            return null;
        }
    }
}
