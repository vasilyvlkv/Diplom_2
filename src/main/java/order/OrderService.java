package order;

import general.BaseService;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class OrderService extends BaseService {
    private static final String ingredientsPath = "/api/ingredients";
    private static final String ordersPath = "/api/orders";

    @Step("Создание заказа c авторизацией")
    public Response createOrder(CreateRequest order, String token) {
        return doPostRequest(ordersPath, order, token);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrder(CreateRequest order) {
        return doPostRequest(ordersPath, order);
    }

    @Step("Получение списка ингредиентов")
    public Response getAllIngredients() {
        return doGetRequest(ingredientsPath);
    }

    @Step("Получение заказа пользователя с авторизацией")
    public Response getOrdersForUser(String token) {
        return doGetRequest(ordersPath, token);
    }

    @Step("Получение заказа пользователя без авторизации")
    public Response getOrdersForUser() {
        return doGetRequest(ordersPath);
    }
}
