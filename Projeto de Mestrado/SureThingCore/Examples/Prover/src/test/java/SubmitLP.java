import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

public class SubmitLP extends BaseTest {

    static JSONObject user_auth;
    static JSONObject user_not_auth;

    @Test(expected = IOException.class) //403 error - not authenticated throws a IOException
    public void notAuthenticated() throws IOException {
        createUsers();

        String loginResponse = null;
        loginResponse = api.postRequest(constants.BASE_URL_VERIFIER, user_not_auth);

        /*JSONParser parseLogin = new JSONParser();
        JSONObject userJson = null;
        try {
            userJson = (JSONObject) parseLogin.parse(loginResponse);
        } catch (
                ParseException ex) {
            ex.printStackTrace();
        }*/

    }

    @Test
    public void submitLP(){
        //first we need to authenticate
        createUsers();
        String loginResponse = null;
        try {
            loginResponse = api.postRequest(constants.BASE_URL_USER, user_auth);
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

        Long userId = (Long) userJson.get("id");
        String username = (String) userJson.get("username");
        String password = (String) userJson.get("password");
        String token = (String) userJson.get("token");

        UserSureThing userSureThing = new UserSureThing(userId, username, password, token);
        JSONObject locationProofWithAuth = new JSONObject();

        locationProofWithAuth.put("geolocation", "Location C");
        locationProofWithAuth.put("proverId", 20);
        locationProofWithAuth.put("verifierId", 40);
        locationProofWithAuth.put("ca", 60);
        locationProofWithAuth.put("timestamp", System.currentTimeMillis());
        locationProofWithAuth.put("evidence", "evidence3");
        try {
            System.out.println(api.postAuthRequest(constants.BASE_URL_VERIFIER, locationProofWithAuth, userSureThing.getToken()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void createUsers(){
        user_auth = new JSONObject();
        user_auth.put("id", null);
        user_auth.put("username", "Diogo");
        user_auth.put("password", "Diogo");
        user_auth.put("token", null);

        user_not_auth = new JSONObject();
        user_not_auth.put("id", null);
        user_not_auth.put("username", "Miguel");
        user_not_auth.put("password", "Miguel");
        user_not_auth.put("token", null);

    }
}
