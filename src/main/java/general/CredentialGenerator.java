package general;

import io.qameta.allure.Step;
import net.datafaker.Faker;
import java.util.Locale;

public class CredentialGenerator {
    private static final Faker faker = new Faker(Locale.ENGLISH);
    private static final int DEFAULT_LENGTH = 16;

    @Step("Случайная строка стандартной длины")
    public static String getString() {
        return faker.regexify(String.format("[a-z0-9]{%d}", DEFAULT_LENGTH));
    }

    @Step("Случайный email")
    public static String getEmail() {
        String format = String.format("%s@%s.ru", getString(), getString());
        System.out.println(format);
        return format;
    }
}
