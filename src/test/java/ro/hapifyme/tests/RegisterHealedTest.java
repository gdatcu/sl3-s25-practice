package ro.hapifyme.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ro.hapifyme.pages.LoginRegisterPage;

/**
 * Solutia temei din Curs 25, 4.4: scenariul "Register" care se vindeca singur.
 * Emailurile difera intentionat ("Emails don't match.") - testul NU creeaza conturi.
 */
public class RegisterHealedTest extends BaseTest {

    private static final String EMAIL = "sl3.s25.a@example.com";
    private static final String OTHER_EMAIL = "sl3.s25.b@example.com";

    @Test(priority = 1, description = "Golden Run: Register cu selectorii corecti")
    public void registerGoldenRun() {
        LoginRegisterPage page = new LoginRegisterPage().openPage().openRegisterForm();
        page.fillRegisterForm("Ana", "Pop", EMAIL, OTHER_EMAIL, "Secret123!").submitRegister();

        Assert.assertEquals(page.emailMismatchErrorText(), "Emails don't match.");
    }

    @Test(priority = 2, description = "Butonul Register redenumit: testul se vindeca")
    public void registerHealedTest() {
        LoginRegisterPage page = new LoginRegisterPage().openPage().openRegisterForm();
        page.fillRegisterForm("Ana", "Pop", EMAIL, OTHER_EMAIL, "Secret123!");

        // Sabotaj: textul butonului "Register" devine "Sign up"
        changeAttribute("input[value='Register']", "value", "Sign up");

        page.submitRegister();   // selectorul vechi -> Healenium il vindeca

        Assert.assertEquals(page.emailMismatchErrorText(), "Emails don't match.");
    }
}
