package ro.hapifyme.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Curs 25, 4.1: un test negativ - pe o pagina proaspata, eroarea de login NU trebuie sa existe.
 * Metoda loginErrorText() are @DisableHealing, deci Healenium nu cauta "ceva asemanator".
 */
public class DisableHealingTest extends BaseTest {

    @Test(description = "Pagina noua de login nu afiseaza eroarea (cu @DisableHealing)")
    public void freshLoginPageHasNoError() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        Assert.assertEquals(page.loginErrorText(), "", "Eroarea de login nu ar trebui sa existe pe o pagina noua");
    }
}
