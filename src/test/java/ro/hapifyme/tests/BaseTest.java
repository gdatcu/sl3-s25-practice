package ro.hapifyme.tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.WebDriverRunner;
import com.epam.healenium.SelfHealingDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.MalformedURLException;
import java.net.URI;

import static com.codeborne.selenide.Selenide.executeJavaScript;

/**
 * Clasa de baza: Selenide -> SelfHealingDriver (Healenium) -> RemoteWebDriver -> Selenium Grid (Docker).
 */
public class BaseTest {

    /** Selenium Grid din docker-compose-healenium.yaml (poate fi suprascris cu SELENIUM_GRID_URL). */
    protected static final String GRID_URL =
            System.getenv().getOrDefault("SELENIUM_GRID_URL", "http://localhost:4444");

    /** Cont inexistent: testele NU au nevoie de credentiale reale si NU creeaza conturi. */
    protected static final String UNKNOWN_EMAIL = "nu.exista.s25@example.com";
    protected static final String WRONG_PASSWORD = "Parola-Gresita-123";

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws MalformedURLException {
        // 1. Capabilitatile pentru Chrome (browserul ruleaza in containerul selenium-chrome)
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");
        // Selenide 7 colecteaza log-urile browserului prin WebDriver BiDi. Fara linia de mai jos,
        // SelfHealingDriver da "UndeclaredThrowableException: Unable to create a BiDi connection".
        options.setCapability("webSocketUrl", true);

        // 2. Driverul "original": conexiune directa la Selenium Grid
        RemoteWebDriver delegate = new RemoteWebDriver(URI.create(GRID_URL).toURL(), options);

        // 3. Il imbracam in SelfHealingDriver: aici intervine Healenium
        SelfHealingDriver driver = SelfHealingDriver.create(delegate);

        // 4. Selenide foloseste driverul vindecator
        WebDriverRunner.setWebDriver(driver);
        Configuration.baseUrl = "https://apps.qualiadept.eu/hapifyme";
        Configuration.timeout = 10000;
        Configuration.reportsFolder = "target/selenide-reports";
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (WebDriverRunner.hasWebDriverStarted()) {
            WebDriverRunner.getWebDriver().quit();
        }
    }

    /** Simuleaza o schimbare facuta de developeri: modifica un atribut al elementului gasit cu cssSelector. */
    protected void changeAttribute(String cssSelector, String attribute, String newValue) {
        executeJavaScript("document.querySelector(arguments[0]).setAttribute(arguments[1], arguments[2]);", cssSelector, attribute, newValue);
        Long left = executeJavaScript("return document.querySelectorAll(arguments[0]).length;", cssSelector);
        if (left == null || left != 0) {
            throw new IllegalStateException("Sabotajul nu a functionat: selectorul " + cssSelector + " inca exista");
        }
        System.out.println("--- AM MODIFICAT DOM-UL: selectorul " + cssSelector + " nu mai exista! ---");
    }
}
