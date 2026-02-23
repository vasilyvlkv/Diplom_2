package steps;

import general.ResponseMessage;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import user.*;
import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

public class UserSteps {

    private final UserService api = new UserService();
    private ValidatableResponse response;

    private static final String MESSAGE_EXISTED_USER = "User already exists";
    private static final String MESSAGE_REQUIRED_FIELD = "Email, password and name are required fields";
    private static final String MESSAGE_INCORRECT_FIELD = "email or password are incorrect";
    private static final String MESSAGE_AUTH_NEEDED = "You should be authorised";
    private static final String ANSWER_ERROR_MESSAGE = "Ошибка в ответе сервера";
    private static final String USER_EDIT_ERROR_MESSAGE = "Учетные данные обновились с ошибкой";
    private static final String INCORRECT_ERROR_MESSAGE = "Некорректное сообщение об ошибке";

    @Step("Регистрация пользователя")
    public UserSteps registerUser(RegisterRequest user) {
        response = api.registerUser(user).then();
        return this;
    }

    @Step("Проверка успешной регистрации")
    public String checkRegister(String email, String name) {
        response.assertThat().statusCode(SC_OK);
        RegisterResponse registerResponse = response.extract().body().as(RegisterResponse.class);
        assertTrue(ANSWER_ERROR_MESSAGE,
                registerResponse.isSuccess() &&
                        (registerResponse.getUser() != null) &&
                        registerResponse.getUser().getEmail().equals(email) &&
                        registerResponse.getUser().getName().equals(name) &&
                        (registerResponse.getAccessToken() != null) &&
                        registerResponse.getAccessToken().startsWith("Bearer ") &&
                        (registerResponse.getRefreshToken() != null));

        return registerResponse.getAccessToken();
    }

    @Step("Проверка неуспешной регистрации с занятым email")
    public void checkExistedEmailRegister() {
        response.assertThat().statusCode(SC_FORBIDDEN);
        ResponseMessage error = response.extract().body().as(ResponseMessage.class);
        assertFalse(error.isSuccess());
        assertEquals(MESSAGE_EXISTED_USER, error.getMessage());
    }

    @Step("Проверка неуспешной регистрации пользователя без обязательного поля")
    public void checkNoFieldRegister() {
        response.assertThat().statusCode(SC_FORBIDDEN);
        ResponseMessage error = response.extract().body().as(ResponseMessage.class);
        assertFalse(error.isSuccess());
        assertEquals(MESSAGE_REQUIRED_FIELD, error.getMessage());
    }

    @Step("Авторизация пользователя")
    public UserSteps loginUser(LoginRequest user, String token) {
        response = api.loginUser(user, token).then();
        return this;
    }

    @Step("Проверка успешной авторизации")
    public void checkLoginUser(String email, String name) {
        response.assertThat().statusCode(SC_OK);
        RegisterResponse loginResponse = response.extract().body().as(RegisterResponse.class);
        assertTrue(ANSWER_ERROR_MESSAGE,
                loginResponse.isSuccess() &&
                        (loginResponse.getUser() != null) &&
                        loginResponse.getUser().getEmail().equals(email) &&
                        loginResponse.getUser().getName().equals(name) &&
                        (loginResponse.getAccessToken() != null) &&
                        loginResponse.getAccessToken().startsWith("Bearer ") &&
                        (loginResponse.getRefreshToken() != null));
    }

    @Step("Проверка неуспешной авторизации")
    public void checkNegativeLoginUser() {
        response.assertThat().statusCode(SC_UNAUTHORIZED);
        ResponseMessage userErrorResponseFromApi = response.extract().body().as(ResponseMessage.class);
        assertFalse(ANSWER_ERROR_MESSAGE, userErrorResponseFromApi.isSuccess());
        assertEquals(INCORRECT_ERROR_MESSAGE, MESSAGE_INCORRECT_FIELD, userErrorResponseFromApi.getMessage());
    }

    @Step("Удаление пользователя")
    public UserSteps deleteUser(String token) {
        response = api.deleteUser(token).then();
        return this;
    }

    @Step("Проверка успешного удаления")
    public void checkDeleteUser() {
        response.assertThat().statusCode(SC_ACCEPTED);
    }

    @Step("Изменение данных пользователя с токеном")
    public UserSteps changeUser(EditRequest user, String token) {
        response = api.patchUser(user, token).then();
        return this;
    }

    @Step("Изменение данных без токена (для проверки 401)")
    public UserSteps changeUser(EditRequest user) {
        response = api.patchUser(user).then();
        return this;
    }

    @Step("Проверка успешного изменения данных пользователя")
    public void checkChangeUser(String expectedEmail, String expectedName) {
        response.assertThat().statusCode(SC_OK);
        EditResponse changeResponse = response.extract().body().as(EditResponse.class);
        assertTrue(ANSWER_ERROR_MESSAGE, changeResponse.isSuccess() && (changeResponse.getUser() != null));

        User user = changeResponse.getUser();
        assertTrue(USER_EDIT_ERROR_MESSAGE, user.getEmail().equals(expectedEmail) && user.getName().equals(expectedName));
    }

    @Step("Проверка неуспешного изменения данных пользователя")
    public void checkNoAuthChangeUser() {
        response.assertThat().statusCode(SC_UNAUTHORIZED);
        ResponseMessage userErrorResponseFromApi = response.extract().body().as(ResponseMessage.class);
        assertFalse(ANSWER_ERROR_MESSAGE, userErrorResponseFromApi.isSuccess());
        assertEquals(INCORRECT_ERROR_MESSAGE, MESSAGE_AUTH_NEEDED, userErrorResponseFromApi.getMessage());
    }
}
