package ro.hapifyme.tests;

import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Curs 25, 4.1 (demo): ce se intampla FARA @DisableHealing?
 * Pasul 1 salveaza istoricul erorii #log_inv; pasul 2 o cauta pe o pagina unde NU exista.
 * Rezultatul este doar afisat (nu facem assert) - il comentam in material.
 */
public class FalsePositiveDemoTest extends BaseTest {

    @Test(priority = 1, description = "Istoric: eroarea exista dupa un login gresit")
    public void step1_errorExistsAfterBadLogin() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        page.fillCredentials(UNKNOWN_EMAIL, WRONG_PASSWORD).submitLogin();
        System.out.println("PAS 1 - eroare gasita: " + page.isLoginErrorDisplayedUnsafe());
    }

    @Test(priority = 2, description = "Pagina noua: eroarea NU exista - dar ce raspunde verificarea fara @DisableHealing?")
    public void step2_freshPageWithoutDisableHealing() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        System.out.println("PAS 2 - eroare gasita (fara @DisableHealing): " + page.isLoginErrorDisplayedUnsafe());
    }
}
