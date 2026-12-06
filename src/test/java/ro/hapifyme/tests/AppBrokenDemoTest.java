package ro.hapifyme.tests;

import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Curs 25, 3.2 (Atentie!): o schimbare care strica APLICATIA, nu doar testul.
 * Serverul hapifyMe proceseaza login-ul doar daca primeste campul name="login_button".
 * Daca developerii redenumesc atributul name, butonul se gaseste, dar serverul ignora formularul.
 * Rezultatul este doar afisat (nu facem assert) - il comentam in material.
 */
public class AppBrokenDemoTest extends BaseTest {

    @Test(description = "name='login_button' redenumit: butonul se gaseste, dar formularul nu mai e procesat")
    public void renamedNameAttributeBreaksTheForm() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        page.fillCredentials(UNKNOWN_EMAIL, WRONG_PASSWORD);
        changeAttribute("input[name='login_button']", "name", "login_broken_v2");
        page.submitLogin();
        System.out.println("EROARE AFISATA DE SERVER: '" + page.loginErrorText() + "' (gol = serverul nu a procesat login-ul)");
    }
}
