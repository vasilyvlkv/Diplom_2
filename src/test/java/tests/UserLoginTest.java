package tests;

import general.CredentialGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;
import user.LoginRequest;
import user.RegisterRequest;

@Feature("Логин пользователя")
public class UserLoginTest {

    private String email;
    private String password;
    private String name;
    public String token;

    private final UserSteps steps = new UserSteps();

    @Before
    @Description("Регистрация пользователя")
    public void setUp() {
        email = CredentialGenerator.getEmail();
        password = CredentialGenerator.getString();
        name = CredentialGenerator.getString();

        token = steps.registerUser(new RegisterRequest(email, password, name)).checkRegister(email, name);
    }

    @Test
    @DisplayName("Успешная авторизация")
    @Description("Ответ 200 и токен на валидные email и пароль")
    public void loginTest() {
        steps.loginUser(new LoginRequest(email, password), token).checkLoginUser(email, name);
    }

    @Test
    @DisplayName("Неуспешная авторизация, невалидный пароль")
    @Description("Ответ 401 на невалидный пароль")
    public void loginInvalidPasswordTest() {
        steps.loginUser(new LoginRequest(email, password.substring(1)), token).checkNegativeLoginUser();
    }

    @Test
    @DisplayName("Неуспешная авторизация, пароль не задан")
    @Description("Ответ 401, если пароль не задан")
    public void loginNoPasswordTest() {
        steps.loginUser(new LoginRequest(email, null), token).checkNegativeLoginUser();
    }

    @Test
    @DisplayName("Неуспешная авторизация, невалидный email")
    @Description("Ответ 401 на невалидный email")
    public void loginInvalidEmailTest() {
        steps.loginUser(new LoginRequest(email.substring(1), password), token).checkNegativeLoginUser();
    }

    @Test
    @DisplayName("Неуспешная авторизация, email не задан")
    @Description("Ответ 401, если email не задан")
    public void loginNoEmailTest() {
        steps.loginUser(new LoginRequest(null, password), token).checkNegativeLoginUser();
    }

    @After
    @Description("Удаление пользователя")
    public void tearDown() {
        steps.deleteUser(token).checkDeleteUser();
    }
}
