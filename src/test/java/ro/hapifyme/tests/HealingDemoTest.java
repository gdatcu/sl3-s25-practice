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
        // Butonul original are name='login_button'; il transformam in name='login_broken_v2'
        renameAttribute("input[name='login_button']", "login_broken_v2");

        // --- ACTIUNEA CARE DECLANSEAZA HEALENIUM ---
        // Page Object-ul cauta in continuare selectorul VECHI: input[name='login_button']
        page.submitLogin();

        // Daca serverul a raspuns, click-ul a functionat datorita vindecarii
        Assert.assertEquals(page.loginErrorText(), "Email or password was incorrect");
    }
}
