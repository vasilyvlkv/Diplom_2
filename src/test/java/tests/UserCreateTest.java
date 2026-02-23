package tests;

import general.CredentialGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;
import user.RegisterRequest;

@Feature("Создание пользователя")
public class UserCreateTest {

    private String email;
    private String password;
    private String name;
    private String token;

    private final UserSteps steps = new UserSteps();

    @Before
    @Description("Инициализация учетных данных")
    public void setUp() {
        email = CredentialGenerator.getEmail();
        password = CredentialGenerator.getString();
        name = CredentialGenerator.getString();
    }

    @Test
    @DisplayName("Успешная регистрация")
    @Description("Ответ 200 и токен на валидные email, пароль и имя")
    public void registerTest() {
        token = steps.registerUser(new RegisterRequest(email, password, name)).checkRegister(email, name);
    }

    @Test
    @DisplayName("Неуспешная регистрация с повторным email")
    @Description("Ответ 403 на зарегистрированный email")
    public void registerEmailTest() {
        token = steps.registerUser(new RegisterRequest(email, password, name)).checkRegister(email, name);
        steps.registerUser(new RegisterRequest(email, password, name)).checkExistedEmailRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация без email")
    @Description("Ответ 400 на отсутствующий email")
    public void registerNoEmailTest() {
        steps.registerUser(new RegisterRequest(null, password, name)).checkNoFieldRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация с пустым email")
    @Description("Ответ 400 на пустой email")
    public void registerEmptyEmailTest() {
        steps.registerUser(new RegisterRequest("", password, name)).checkNoFieldRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация без пароля")
    @Description("Ответ 400 на отсутствующий пароль")
    public void registerNoPasswordTest() {
        steps.registerUser(new RegisterRequest(email, null, name)).checkNoFieldRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация с пустым паролем")
    @Description("Ответ 400 на пустой пароль")
    public void registerEmptyPasswordTest() {
        steps.registerUser(new RegisterRequest(email, "", name)).checkNoFieldRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация без имени")
    @Description("Ответ 400 на отсутствующее имя")
    public void registerNoNameTest() {
        steps.registerUser(new RegisterRequest(email, password, null)).checkNoFieldRegister();
    }

    @Test
    @DisplayName("Неуспешная регистрация с пустым именем")
    @Description("Ответ 400 на пустое имя")
    public void registerEmptyNameTest() {
        steps.registerUser(new RegisterRequest(email, password, "")).checkNoFieldRegister();
    }

    @After
    @Description("Удаление пользователя")
    public void tearDown() {
        if (token != null) {
            steps.deleteUser(token).checkDeleteUser();
        }
    }
}
