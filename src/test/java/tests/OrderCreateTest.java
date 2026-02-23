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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Feature("Создание заказа")
public class OrderCreateTest {

    private List<String> orderIngredients;
    private final OrderSteps orderSteps = new OrderSteps();
    private final UserSteps userSteps = new UserSteps();
    private String email;
    private String password;
    private String name;
    public String token;

    @Before
    @Description("Регистрация пользователя и выбор ингредиентов заказа")
    public void setUp() {
        email = CredentialGenerator.getEmail();
        password = CredentialGenerator.getString();
        name = CredentialGenerator.getString();

        token = userSteps.registerUser(new RegisterRequest(email, password, name)).checkRegister(email, name);

        OrderSteps ingredients = orderSteps.getAllIngredients();
        orderIngredients = Arrays.asList(
                ingredients.getFirstBun(),
                ingredients.getFirstFilling(),
                ingredients.getFirstSauce());
    }

    @Test
    @DisplayName("Успешное создание заказа")
    @Description("Заказ с авторизацией и валидными ингредиентами")
    public void createOrderTest() {
        CreateRequest order = new CreateRequest(orderIngredients);
        orderSteps.createOrder(order, token).checkCreateOrder();
    }

    @Test
    @DisplayName("Успешное создание заказа")
    @Description("Заказ без авторизации и валидными ингредиентами")
    public void createOrderNotAuthTest() {
        CreateRequest order = new CreateRequest(orderIngredients);
        orderSteps.createOrder(order).checkCreateOrder();
    }

    @Test
    @DisplayName("Неуспешное создание заказа")
    @Description("Ответ 400 на заказ без авторизации и без ингредиентов")
    public void createOrderNoIngredientTest() {
        CreateRequest order = new CreateRequest();
        orderSteps.createOrder(order).checkNoIngredientOrder();
    }

    @Test
    @DisplayName("Неуспешное создание заказа")
    @Description("Ответ 500 на заказ с невалидным ингредиентом")
    public void createOrderInvalidIngredientTest() {
        List<String> customOrderIngredients = new ArrayList<>(orderIngredients);
        customOrderIngredients.add(orderSteps.getAllIngredients().getFirstSauce().substring(1));
        CreateRequest order = new CreateRequest(customOrderIngredients);
        orderSteps.createOrder(order).checkInvalidIngredientOrder();
    }

    @After
    @Description("Удаление пользователя")
    public void tearDown() {
        userSteps.deleteUser(token).checkDeleteUser();
    }
}
