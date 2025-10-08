import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class RefreshToken extends BaseTest {

    static JSONObject user1;
    static String first_token;

    @Test
    public void refreshToken(){
        createUser();

        String loginResponse = null;
        try {
            loginResponse = api.postRequest(constants.BASE_URL_USER, user1);
        } catch (
                IOException e) {
            e.printStackTrace();
        }

        JSONParser parseLogin = new JSONParser();
        JSONObject userJson = null;
        try {
            userJson = (JSONObject) parseLogin.parse(loginResponse);
        } catch (
                ParseException ex) {
            ex.printStackTrace();
        }
        //Using the JSON simple library parse the string into a json object

        assertNotNull(userJson.get("id"));
        assertNotNull(userJson.get("token"));

        first_token = (String) userJson.get("token");


        Long userId = (Long) userJson.get("id");
        String username = (String) userJson.get("username");
        String password = (String) userJson.get("password");
        String token = (String) userJson.get("token");

        String refreshResponse = null;
        try {
            TimeUnit.SECONDS.sleep(5);
            refreshResponse = api.getAuthRequest(constants.BASE_URL_REFRESH, "id", userId, token);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONParser parseRefresh = new JSONParser();
        JSONObject userRefresh = new JSONObject();
        try {
            userRefresh = (JSONObject) parseRefresh.parse(refreshResponse);
        } catch (ParseException ex) {
            ex.printStackTrace();
        }
        //Using the JSON simple library parse the string into a json object
        Long userRefreshId = (Long) userRefresh.get("id");
        String usernameRefresh = (String) userRefresh.get("username");
        String passwordRefresh = (String) userRefresh.get("password");
        String new_token = (String) userRefresh.get("token");

        //Important Test
        assertThat(first_token, not(equalTo(new_token)));

        //others
        assertEquals(userRefreshId, userId);
        assertEquals(usernameRefresh, username);
        assertEquals(passwordRefresh, password);



    }

    public static void createUser(){
        user1 = new JSONObject();
        user1.put("id", null);
        user1.put("username", "Diogo");
        user1.put("password", "Diogo");
        user1.put("token", null);
    }

}
