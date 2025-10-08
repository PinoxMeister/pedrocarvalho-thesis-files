import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertNotNull;

public class SignUp extends BaseTest {
    static JSONObject user1;

    @Test
    public void signUp(){

        createUser();
        String loginResponse = null;
        try {
            loginResponse = api.postRequest(constants.BASE_URL_USER, user1);
        } catch (IOException e) {
            e.printStackTrace();
        }

        JSONParser parseLogin = new JSONParser();
        JSONObject userJson = null;
        try {
            userJson = (JSONObject) parseLogin.parse(loginResponse);
        } catch (ParseException ex) {
            ex.printStackTrace();
        }
        //Using the JSON simple library parse the string into a json object

        assertNotNull(userJson.get("id"));
        assertNotNull(userJson.get("token"));


        Long userId = (Long) userJson.get("id");
        String username = (String) userJson.get("username");
        String password = (String) userJson.get("password");
        String token = (String) userJson.get("token");
    }

    public static void createUser(){
        user1 = new JSONObject();
        user1.put("id", null);
        user1.put("username", "Diogo");
        user1.put("password", "Diogo");
        user1.put("token", null);
    }


}


