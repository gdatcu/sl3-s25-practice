package ro.hapifyme.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Golden Run (Curs 25, 2.4): login cu selectorii corecti.
 * Healenium salveaza "amprenta" fiecarui element gasit (tag, atribute, text, pozitie in DOM).
 * Folosim un cont inexistent: ne intereseaza click-ul pe buton, nu login-ul reusit.
 */
public class HealeniumLoginTest extends BaseTest {

    @Test(description = "Golden Run: formularul de login trimis cu selectorii corecti")
    public void goldenRunLoginTest() {
        LoginRegisterPage page = new LoginRegisterPage().openPage();
        page.fillCredentials(UNKNOWN_EMAIL, WRONG_PASSWORD).submitLogin();

        // Mesajul serverului dovedeste ca formularul a fost trimis (deci click-ul a functionat)
        Assert.assertEquals(page.loginErrorText(), "Email or password was incorrect");
    }
}
