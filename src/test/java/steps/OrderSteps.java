package steps;

import general.ResponseMessage;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import order.*;
import static org.apache.http.HttpStatus.*;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.*;

public class OrderSteps {

    private final OrderService api = new OrderService();
    private ValidatableResponse response;

    private static final String MESSAGE_INVALID_INGREDIENT = "Ingredient ids must be provided";
    private static final String MESSAGE_AUTH_NEEDED = "You should be authorised";
    private static final String ANSWER_ERROR_MESSAGE = "Ошибка в ответе сервера";
    private static final String ORDERS_ERROR_MESSAGE = "Ошибка в списке заказов";
    private static final String ORDERS_LIMIT_ERROR_MESSAGE = "Превышен лимит заказов";
    private static final String NO_INGREDIENT_ERROR_MESSAGE = "Ингредиент не найден";
    private static final String INCORRECT_ERROR_MESSAGE = "Некорректное сообщение об ошибке";

    @Step("Создание заказа с токеном")
    public OrderSteps createOrder(CreateRequest order, String token) {
        response = api.createOrder(order, token).then();
        return this;
    }

    @Step("Создание заказа без токена")
    public OrderSteps createOrder(CreateRequest order) {
        response = api.createOrder(order).then();
        return this;
    }

    @Step("Проверка успешного создания заказа")
    public void checkCreateOrder() {
        response.assertThat().statusCode(SC_OK);
        CreateResponse orderCreateResponseFromApi = response.extract().body().as(CreateResponse.class);
        assertTrue(ANSWER_ERROR_MESSAGE,
                (orderCreateResponseFromApi.getName() != null) &&
                        (orderCreateResponseFromApi.getOrder() != null) &&
                        (orderCreateResponseFromApi.getOrder().getNumber() != null) &&
                        orderCreateResponseFromApi.isSuccess());
    }

    @Step("Неуспешный заказ с невалидным ингредиентом")
    public void checkInvalidIngredientOrder() {
        response.assertThat().statusCode(SC_INTERNAL_SERVER_ERROR);
     }

    @Step("Неуспешный заказ без ингредиентов")
    public void checkNoIngredientOrder() {
        response.assertThat().statusCode(SC_BAD_REQUEST);
        ResponseMessage orderErrorResponseFromApi = response.extract().body().as(ResponseMessage.class);
        assertFalse(ANSWER_ERROR_MESSAGE, orderErrorResponseFromApi.isSuccess());
        assertEquals(INCORRECT_ERROR_MESSAGE, MESSAGE_INVALID_INGREDIENT, orderErrorResponseFromApi.getMessage());
    }

    @Step("Список ингредиентов")
    public OrderSteps getAllIngredients() {
        response = api.getAllIngredients().then();
        return this;
    }

    @Step("Первая булочка в списке ингредиентов")
    public String getFirstBun() {
        IngredientsResponse ingredientsResponseFromApi = response.extract().body().as(IngredientsResponse.class);
        return ingredientsResponseFromApi.getData().stream().filter(type -> "bun".equals(type.getType()))
                .map(Ingredient::getId).findFirst().orElseThrow(() -> new RuntimeException(NO_INGREDIENT_ERROR_MESSAGE));
    }

    @Step("Первая начинка в списке ингредиентов")
    public String getFirstFilling() {
        IngredientsResponse ingredientsResponseFromApi = response.extract().body().as(IngredientsResponse.class);
        return ingredientsResponseFromApi.getData().stream().filter(type -> "main".equals(type.getType()))
                .map(Ingredient::getId).findFirst().orElseThrow(() -> new RuntimeException(NO_INGREDIENT_ERROR_MESSAGE));
    }

    @Step("Первый соус в списке ингредиентов")
    public String getFirstSauce() {
        IngredientsResponse ingredientsResponseFromApi = response.extract().body().as(IngredientsResponse.class);
        return ingredientsResponseFromApi.getData().stream().filter(type -> "sauce".equals(type.getType()))
                .map(Ingredient::getId).findFirst().orElseThrow(() -> new RuntimeException(NO_INGREDIENT_ERROR_MESSAGE));
    }

    @Step("Получение информации о заказе")
    public OrderSteps getOrder(String token) {
        response = api.getOrdersForUser(token).then();
        return this;
    }

    @Step("Получение информации о заказе")
    public OrderSteps getOrder() {
        response = api.getOrdersForUser().then();
        return this;
    }

    @Step("Проверка неуспешного ответа по заказам")
    public void checkNoTokenOrder() {
        response.assertThat().statusCode(SC_UNAUTHORIZED);
        ResponseMessage orderErrorResponseFromApi = response.extract().body().as(ResponseMessage.class);
        assertFalse(ANSWER_ERROR_MESSAGE, orderErrorResponseFromApi.isSuccess());
        assertEquals(INCORRECT_ERROR_MESSAGE, MESSAGE_AUTH_NEEDED, orderErrorResponseFromApi.getMessage());
    }

    @Step("Проверка успешного ответа по заказам")
    public void checkGetOrder() {
        response.assertThat().statusCode(SC_OK);
        OrderUserResponse orderUserResponseFromApi = response.extract().body().as(OrderUserResponse.class);
        assertTrue(ANSWER_ERROR_MESSAGE,
                orderUserResponseFromApi.isSuccess() &&
                        (orderUserResponseFromApi.getOrders() != null) &&
                        !orderUserResponseFromApi.getOrders().isEmpty());

        for (UserOrders orders : orderUserResponseFromApi.getOrders()) {
            assertTrue(ORDERS_ERROR_MESSAGE,
                    (orders.getIngredients() != null) &&
                            (orders.get_id() != null) &&
                            (orders.getStatus() != null) &&
                            (orders.getCreatedAt() != null) &&
                            (orders.getUpdatedAt() != null));

        }

        assertFalse(ORDERS_LIMIT_ERROR_MESSAGE, orderUserResponseFromApi.getOrders().size() > 50);
    }
}
