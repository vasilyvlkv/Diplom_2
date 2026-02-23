package tests;

import general.CredentialGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.junit4.DisplayName;
import order.CreateRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.OrderSteps;
import steps.UserSteps;
import user.RegisterRequest;

import java.util.Arrays;

@Feature("Получение заказов конкретного пользователя")
public class OrderListTest {
    private final OrderSteps orderSteps = new OrderSteps();
    private final UserSteps userSteps = new UserSteps();
    private String email;
    private String password;
    private String name;
    public String token;

    @Before
    @Description("Регистрация пользователя и создание заказа")
    public void setUp() {
        email = CredentialGenerator.getEmail();
        password = CredentialGenerator.getString();
        name = CredentialGenerator.getString();

        token = userSteps.registerUser(new RegisterRequest(email, password, name)).checkRegister(email, name);

        OrderSteps ingredients = orderSteps.getAllIngredients();
        orderSteps.createOrder(new CreateRequest(Arrays.asList(
                ingredients.getFirstBun(),
                ingredients.getFirstFilling(),
                ingredients.getFirstSauce())), token).checkCreateOrder();
    }

    @Test
    @DisplayName("Успешное получение списка заказов")
    @Description("Запрос авторизованного пользователя")
    public void getOrderListTest() {
        orderSteps.getOrder(token).checkGetOrder();
    }

    @Test
    @DisplayName("Неуспешное получение списка заказов")
    @Description("Запрос неавторизованного пользователя")
    public void getOrderListNotAuthTest() {
        orderSteps.getOrder().checkNoTokenOrder();
    }

    @After
    @Description("Удаление пользователя")
    public void tearDown() {
        userSteps.deleteUser(token).checkDeleteUser();
    }
}
