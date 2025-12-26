import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("User management")
@Feature("Get token")

public class GetTokenTest {

    @DataProvider(name = "authData")
    public Object[][] authData() {
        return new Object[][]{
                // username,        password,       expectSuccess
                {"admin",          "password123",  true},   // валидные
                {"admin",          "wrong-pass",   false},  // неверный пароль
                {"ghost-user",     "password123",  false},  // несуществующий пользователь
                {"",               "password123",  false},  // пустой логин
                {"admin",          "",             false},  // пустой пароль
        };
    }


     private static final Logger logger= LogManager.getLogger(GetTokenTest.class);
     @Test( dataProvider = "authData", priority = 1)
     @Story("Try to get token use different values")
     @Severity(SeverityLevel.BLOCKER)

     public void getToken_parametrized(String username, String password, boolean expectSuccess) {
         logger.info("Scenario: Verify how system will be react when we put different credentials");

         APIServices apiServices = new APIServices();
         Allure.step("Create service: " + apiServices);
         Response response = Allure.step(
                 String.format("Request token for user='%s'", username),
                 () -> apiServices.getToken(username, password)
         );

         int code = response.statusCode();
         String body = response.getBody().asString();
         Allure.step("Status=" + code + ", body=" + body);

         if (expectSuccess) {
             // Успешный кейс: ожидаем 200 и наличие токена
             Assert.assertEquals(code, 200, "Expect status code 200. Body: " + body);

             // Имя поля смотри по реальному ответу (часто 'token' или 'access_token').
             String token = response.jsonPath().getString("token");
             Assert.assertNotNull(token, "Token is not presented");
             Assert.assertFalse(token.isEmpty(), "Token is EMPTY");

         } else {
             // Негативный кейс: статус и тело могут отличаться в зависимости от API.
             // Некоторые API возвращают 200 с reason="Bad credentials",
             // другие — 401/403 с полем error. Поэтому проверяем гибко.

             // Если хочешь жестко ожидать 401 — замени на Assert.assertEquals(code, 401, ...)
             Assert.assertTrue(code == 200 || code == 400 || code == 401 || code == 403,
                     "Expect unsuccessful status code (200/400/401/403), but we received :  " + code);

             String token = response.jsonPath().getString("token");
             Assert.assertTrue(token == null || token.isEmpty(), "В ошибочном ответе token не должен присутствовать");

             String reason = response.jsonPath().getString("reason");
             String error = response.jsonPath().getString("error");
             Assert.assertTrue(
                     (reason != null && !reason.isEmpty()) || (error != null && !error.isEmpty()),
                     "В ошибочном ответе ожидаем причину (reason/error). Body: " + body
             );
         }
     }
}
