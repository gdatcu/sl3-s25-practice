package ro.hapifyme.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Curs 25, 3.2: "developerii" redenumesc butonul de login, iar Healenium il gaseste totusi.
 * Ruleaza DUPA HealeniumLoginTest (Healenium are nevoie de Golden Run).
 */
public class HealingDemoTest extends BaseTest {

    @Test(description = "Butonul de login redenumit: testul trece datorita Healenium")
    public void testWithSimulatedUiChange() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        page.fillCredentials(UNKNOWN_EMAIL, WRONG_PASSWORD);

        // --- SIMULAREA SCHIMBARII FACUTE DE DEVELOPERI ---
        // Textul butonului se schimba din "Login" in "Sign in"
        changeAttribute("input[value='Login']", "value", "Sign in");

        // --- ACTIUNEA CARE DECLANSEAZA HEALENIUM ---
        // Page Object-ul cauta in continuare selectorul VECHI: input[value='Login']
        page.submitLogin();

        // Daca serverul a raspuns, click-ul a functionat datorita vindecarii
        Assert.assertEquals(page.loginErrorText(), "Email or password was incorrect");
    }
}
