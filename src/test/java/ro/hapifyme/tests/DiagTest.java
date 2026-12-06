package ro.hapifyme.tests;

import com.codeborne.selenide.WebDriverRunner;
import org.testng.annotations.Test;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.sleep;

/** TEMPORAR: ce vede browserul din Selenium Grid. */
public class DiagTest extends BaseTest {
    @Test
    public void diag() {
        open("/login_register.php");
        sleep(3000);
        System.out.println("DIAG url=" + WebDriverRunner.url());
        System.out.println("DIAG title=" + executeJavaScript("return document.title;"));
        System.out.println("DIAG body=" + executeJavaScript("return document.body ? document.body.innerText.slice(0,400) : 'no body';"));
        System.out.println("DIAG ids=" + executeJavaScript("return [...document.querySelectorAll('[id]')].map(e=>e.id).join(',');"));
    }
}
