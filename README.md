# MLP Appium Test Automation

Mobile test automation project for the Milli Piyango application, built with Java, Appium, Cucumber, and TestNG. The project manages iOS and Android test flows using the Page Object Model approach.

## Technology stack

- Java 17
- Maven
- Appium Java Client 9.1.0
- Appium Server
- Selenium 4.18.0
- Cucumber-JVM 7.8.0
- TestNG 7.8.0
- Allure Report
- SLF4J / Log4j-compatible logging

## Test scope

Feature files are located under `src/test/resources/features`:

- `Login.feature`: successful, invalid-credential, and empty-field login checks
- `DrawResults.feature`: validation of draw results using game filters
- `GamingHistory.feature`: ticket history, filtering, and ticket details
- `Withdrawal.feature`: adding an IBAN, withdrawing money, and removing an IBAN

## Project structure

```text
src/test/
├── java/
│   ├── pages/           # Page Object classes
│   ├── stepDefinitions/ # Cucumber step definitions
│   ├── testRunners/     # TestRunner and FailedTestRunner
│   └── utils/           # DriverFactory, Hooks, config, and common actions
└── resources/
    ├── features/        # Cucumber feature files
    ├── testng.xml       # TestNG platform parameter and suite definition
    └── allure.properties
```

## Requirements

- JDK 17 or later
- Maven 3.9 or later
- Node.js
- Appium and the required drivers
- Android SDK, ADB, and a connected Android device/emulator for Android tests
- macOS, Xcode, WebDriverAgent signing configuration, and a connected device for iOS tests

The Appium application is started locally by `DriverFactory`. Therefore, `appiumJSPath` must point to the Appium JavaScript file on the local machine.

## Configuration

The tests read `src/test/resources/config.properties`. This file is ignored by Git and must not be committed to the repository.

Example structure:

```properties
appiumJSPath=/absolute/path/to/appium/build/lib/main.js
appiumIPAddress=127.0.0.1
appiumPort=4723
appiumServerUrl=http://127.0.0.1:4723
implicitWait=10

androidUdid=<android-device-id>
androidAppPackage=<android-app-package>
androidAppActivity=<android-app-activity>

iosUdid=<ios-device-udid>
iosBundleId=<ios-bundle-id>
iosDeviceName=<ios-device-name>
iosXcodeOrgId=<apple-development-team-id>
iosXcodeSigningId=Apple Development
iosUpdatedWDABundleId=<wda-bundle-id>
iosUsePrebuiltWDA=false
# Required only when iosUsePrebuiltWDA=true:
iosDerivedDataPath=<absolute-path-to-persistent-wda-derived-data>
# Optional minimum OS for the WDA build, not the connected device's OS version:
iosWdaDeploymentTarget=17.0

correct.tc.id=<test-user-id>
correct.account.no=<test-account-number>
correct.email=<test-email>
correct.password=<test-password>
iban.no=<test-iban>
short.name1=<iban-short-name>
price1=<withdrawal-price>
```

Do not commit test-user credentials, passwords, IBANs, or signing information to source control.

## Running the tests

Maven runs the TestNG suite in order: `TestRunner` executes first, then `FailedTestRunner` retries scenarios recorded in `target/failedrerun.txt` once. The Allure report is generated automatically afterward.

Run all tests with Maven:

```bash
mvn clean test
```

Run Android tests:

```bash
mvn clean test -Dplatform=Android
```

Run only the Android successful-login scenario; any failure is retried once automatically:

```bash
mvn clean test -Dplatform=Android -Dcucumber.filter.tags=@SuccessfulLogin
```

Run iOS tests:

```bash
mvn clean test -Dplatform=IOS
```

To validate compilation without running tests:

```bash
mvn -DskipTests test-compile
```

To run only the retry runner manually after a previous test run:

```bash
mvn -Dtest=FailedTestRunner test
```

## Reporting

### Allure Report

Allure is the primary reporting tool for this project. Cucumber results are collected under `target/allure-results`, and an HTML report is generated automatically at the end of the test lifecycle.

```text
target/site/allure-maven-plugin/index.html
```

After `mvn test` or `mvn clean test` finishes, the report path is printed in the terminal:

```text
Allure report: file:///.../target/site/allure-maven-plugin/index.html
```

If the tests are run directly from an IDE, the report can be generated manually:

```bash
mvn allure:report
```

For failed scenarios, a screenshot is attached to the Cucumber scenario through `Hooks.java` and can be viewed in the Allure report.

### Cucumber HTML

Basic HTML reports are generated at:

- `Reports/CucumberReport/Reports.html`
- `Reports/CucumberReport/FailedReports.html`

### Terminal output

Cucumber’s `pretty` and `summary` plugins display test steps and summary results in the terminal.

## Runners

- `TestRunner`: runs all feature files, generates Allure/Cucumber results, and writes failed scenarios to the rerun list.
- `FailedTestRunner`: reruns the failed scenarios listed in `target/failedrerun.txt`.

## Platform selection

The platform is resolved in the following order:

1. The `-Dplatform=ios|android` system property (case insensitive)
2. The `platform` parameter in the TestNG XML
3. The `PLATFORM` environment variable
4. `IOS` by default

The default platform in `src/test/resources/testng.xml` is `Android`.

### Real iPhone and signed WDA

`iosXcodeOrgId` must be the Team ID shown for the signing team, not the identifier
in parentheses in an Apple Development certificate's display name. The matching
Apple account must be available in Xcode Settings > Apple Accounts.

To use a WDA build with a minimum deployment target supported by the installed SDK,
set `iosUsePrebuiltWDA=true` and `iosDerivedDataPath` to a persistent local directory,
then build the signed test runner:

```bash
python3 scripts/build-ios-wda.py
```

Run this again when the provisioning profile expires or after changing the WDA
version, signing team, bundle ID, or device. On the iPhone, enable Developer Mode
and trust your own developer certificate under Settings > General > VPN & Device
Management if iOS requests it. A successful build or a paired device alone does
not prove that an Appium session can start.

See [the iOS locator audit](docs/ios-locator-audit.md) for device checks,
validated locators, and remaining test-data requirements.

## Security and contribution guidelines

- Do not commit `config.properties`.
- Do not put real user credentials in feature files or this README.
- Keep the separation between Page Objects, Step Definitions, and feature files.
- Do not add test results or generated report folders to source control.
