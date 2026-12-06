package ro.hapifyme.tests;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Doar pentru CI: capturi de ecran cu raportul Healenium si cu Selenium Grid UI (pentru material).
 * Foloseste un RemoteWebDriver simplu (fara Healenium), ca sa nu creeze un raport nou.
 */
public class ReportScreenshotTest {

    @Test
    public void captureScreenshots() throws Exception {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1600,1000");
        String grid = System.getenv().getOrDefault("SELENIUM_GRID_URL", "http://localhost:4444");
        String reportUrl = System.getProperty("reportUrl", "http://hlm-backend:7878/healenium/report/");
        RemoteWebDriver driver = new RemoteWebDriver(URI.create(grid).toURL(), options);
        try {
            Files.createDirectories(Path.of("target/screenshots"));
            driver.get(reportUrl);
            Thread.sleep(3000);
            // Deschidem randul cu clasa vindecata, ca sa se vada selectorul vechi si cel nou
            for (var row : driver.findElements(org.openqa.selenium.By.xpath("//*[contains(text(),'LoginRegisterPage')]"))) {
                try { row.click(); break; } catch (Exception ignored) { }
            }
            Thread.sleep(1500);
            save(driver, "healenium-report.png");
            driver.get("http://localhost:4444/ui/");
            Thread.sleep(3000);
            save(driver, "selenium-grid-ui.png");
        } finally {
            driver.quit();
        }
    }

    private void save(RemoteWebDriver driver, String name) throws Exception {
        File png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(png.toPath(), Path.of("target/screenshots", name), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot salvat: target/screenshots/" + name);
    }
}
