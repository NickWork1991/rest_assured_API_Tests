import co.apinikita.app.AuthRequest;
import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;


public class APIServices {



    private final String BASE_URL="https://restful-booker.herokuapp.com";
    private final String TOKEN_URL="https://restful-booker.herokuapp.com/auth";
    private final Gson gson = new Gson();


    @Step("Method to get Token where we put username and password")
    public Response getToken (String username, String password){
        AuthRequest authRequest = new AuthRequest(username, password);
        return RestAssured.
                given()
                .contentType(ContentType.JSON)
                .body(gson.toJson(authRequest))
                .log().body()
                .when()
                .post(TOKEN_URL)
                .then()
                .log().body()
                .extract()
                .response();
    }
}
