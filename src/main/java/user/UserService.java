package user;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import general.BaseService;

public class UserService extends BaseService{
    private static final String registerPath = "/api/auth/register";
    private static final String loginPath = "/api/auth/login";
    private static final String userPath = "/api/auth/user";

    @Step("Создание пользователя")
    public Response registerUser(RegisterRequest user) {
        return doPostRequest(registerPath, user);
    }

    @Step("Авторизация пользователя")
    public Response loginUser(LoginRequest login, String token) {
        return doPostRequest(loginPath, login, token);
    }

    @Step("Изменение данных пользователя")
    public Response patchUser(EditRequest user, String token) {
        return doPatchRequest(userPath, user, token);
    }

    @Step("Изменение данных пользователя без авторизации")
    public Response patchUser(EditRequest user) {
        return doPatchRequest(userPath, user);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String token) {
        return doDeleteRequest(userPath, token);
    }
}
