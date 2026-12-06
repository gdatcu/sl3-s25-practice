package ro.hapifyme.pages;

import com.codeborne.selenide.SelenideElement;
import com.epam.healenium.annotation.DisableHealing;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object (Selenide) pentru pagina login_register.php din hapifyMe.
 *
 * Healenium salveaza referinta unui selector impreuna cu metoda in care a fost folosit.
 * De aceea Golden Run-ul si testul "sabotat" trec prin ACEEASI metoda (ex: submitLogin()).
 */
public class LoginRegisterPage {

    // --- Formularul de login ---
    private final SelenideElement emailInput = $("#emailId");
    private final SelenideElement passwordInput = $("#passwordId");
    // Selector dupa textul butonului ("Login") - exact genul de selector care se strica la o redenumire
    private final SelenideElement loginButton = $("input[value='Login']");
    private final SelenideElement loginError = $("#log_inv");

    // --- Formularul de inregistrare (ascuns pana la click pe "Register here!") ---
    private final SelenideElement registerLink = $("#signup");
    private final SelenideElement firstName = $("input[name='reg_fname']");
    private final SelenideElement lastName = $("input[name='reg_lname']");
    private final SelenideElement email = $("input[name='reg_email']");
    private final SelenideElement emailConfirm = $("input[name='reg_email2']");
    private final SelenideElement password = $("#reg_password");
    private final SelenideElement passwordConfirm = $("#reg_password2");
    private final SelenideElement registerButton = $("input[value='Register']");
    private final SelenideElement emailMismatchError = $("#em_match");

    public LoginRegisterPage openPage() {
        open("/login_register.php");
        return this;
    }

    public LoginRegisterPage fillCredentials(String userEmail, String userPassword) {
        emailInput.setValue(userEmail);
        passwordInput.setValue(userPassword);
        return this;
    }

    public void submitLogin() {
        loginButton.click();
    }

    public LoginRegisterPage openRegisterForm() {
        registerLink.click();
        return this;
    }

    public LoginRegisterPage fillRegisterForm(String first, String last, String mail, String mailConfirm, String pass) {
        firstName.setValue(first);
        lastName.setValue(last);
        email.setValue(mail);
        emailConfirm.setValue(mailConfirm);
        password.setValue(pass);
        passwordConfirm.setValue(pass);
        return this;
    }

    public void submitRegister() {
        registerButton.click();
    }

    // --- Verificari: aici NU vrem vindecare (vezi Curs 25, 4.1) ---

    /** Textul erorii de login, sau "" daca eroarea nu exista. */
    @DisableHealing
    public String loginErrorText() {
        return loginError.exists() ? loginError.getText() : "";
    }

    /** Textul erorii "Emails don't match.", sau "" daca eroarea nu exista. */
    @DisableHealing
    public String emailMismatchErrorText() {
        return emailMismatchError.exists() ? emailMismatchError.getText() : "";
    }

    /** ACEEASI verificare, dar FARA @DisableHealing - doar pentru demo-ul din FalsePositiveDemoTest. */
    public boolean isLoginErrorDisplayedUnsafe() {
        return loginError.exists();
    }
}
