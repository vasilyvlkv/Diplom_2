package tests;

import general.CredentialGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;
import user.EditRequest;
import user.RegisterRequest;

@Feature("Изменение данных пользователя")
public class UserEditTest {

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
    @DisplayName("Успешное изменение email")
    @Description("Ответ 200 и обновлённые данные на запрос с токеном")
    public void loginEditEmailTest() {
        steps.changeUser(new EditRequest(email.substring(1), name), token)
                .checkChangeUser(email.substring(1), name);
    }

    @Test
    @DisplayName("Успешное изменение имени")
    @Description("Ответ 200 и обновлённые данные на запрос с токеном")
    public void loginEditNameTest() {
        steps.changeUser(new EditRequest(email, name.substring(1)), token).checkChangeUser(email, name.substring(1));
    }

    @Test
    @DisplayName("Успешное изменение и email, и имени")
    @Description("Ответ 200 и обновлённые данные на запрос с токеном")
    public void loginEditCredentialsTest() {
        steps.changeUser(new EditRequest(email.substring(1), name.substring(1)), token)
                .checkChangeUser(email.substring(1), name.substring(1));
    }

    @Test
    @DisplayName("Неуспешное изменение email без авторизации")
    @Description("Ответ 401 на запрос без токена")
    public void loginEditEmailNotAuthTest() {
        steps.changeUser(new EditRequest(email.substring(1), name))
                .checkNoAuthChangeUser();
    }

    @Test
    @DisplayName("Неуспешное изменение имени без авторизации")
    @Description("Ответ 401 на запрос без токена")
    public void loginEditNameNotAuthTest() {
        steps.changeUser(new EditRequest(email, name.substring(1)))
                .checkNoAuthChangeUser();
    }

    @Test
    @DisplayName("Неуспешное изменение и email, и имени без авторизации")
    @Description("Ответ 401 на запрос без токена")
    public void loginEditCredentialsNotAuthTest() {
        steps.changeUser(new EditRequest(email.substring(1), name.substring(1)))
                .checkNoAuthChangeUser();
    }

    @Test
    @DisplayName("Неуспешное изменение учетных данных с невалидной авторизацией")
    @Description("Ответ 401 на запрос с некорректным токеном")
    public void loginEditCredentialsInvalidTokenTest() {
        steps.changeUser(new EditRequest(email.substring(1), name.substring(1)), token.substring(10))
                .checkNoAuthChangeUser();
    }

    @After
    @Description("Удаление пользователя")
    public void tearDown() {
        steps.deleteUser(token).checkDeleteUser();
    }
}
