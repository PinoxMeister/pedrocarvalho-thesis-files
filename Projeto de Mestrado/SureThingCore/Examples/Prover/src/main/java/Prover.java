import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class Prover {
    public static void main(String[] args) {

        //login_submitLP();


        String badResponse;
        try {

            //URL url = new URL("http://localhost:8081/api/v1/verifier");
            //Request to check that it is declined

            JSONObject locationProof = new JSONObject();
            locationProof.put("geolocation", "Location C");
            locationProof.put("proverId", 20);
            locationProof.put("verifierId", 40);
            locationProof.put("ca", 60);
            locationProof.put("timestamp", new Timestamp(System.currentTimeMillis()));
            locationProof.put("evidence", "evidence3");

            badResponse = api.postRequest(constants.BASE_URL_VERIFIER, locationProof);
        } catch (Exception ex) {
            //Supposed to enter here
            System.out.println("enter here");
            login_and_rest();
        }

    }

    public static void login_and_rest(){

        //Login Request
        //URL urlLogin = new URL("http://localhost:8081/api/v1/user");

        JSONObject user = new JSONObject();
        user.put("id", null);
        user.put("username", "Diogo");
        user.put("password", "Diogo");
        user.put("token", null);

        String loginResponse = null;
        try {
            loginResponse = api.postRequest(constants.BASE_URL_USER, user);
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
        Long userId = (Long) userJson.get("id");
        String username = (String) userJson.get("username");
        String password = (String) userJson.get("password");
        String token = (String) userJson.get("token");

        System.out.println("User{" +
                "id=" + userId +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", token='" + token + '\'' +
                '}');




        //Wait 5 seconds, refresh the token and store the LP
        JSONObject userRefresh = new JSONObject();
        //userRefresh.put("id", userId);
        //userRefresh.put("username", username);
        //userRefresh.put("password", password);
        //userRefresh.put("token", token);

        String refreshResponse = null;
        try {
            TimeUnit.SECONDS.sleep(5);
            refreshResponse = api.getAuthRequest(constants.BASE_URL_REFRESH, "id", userId, token);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONParser parseRefresh = new JSONParser();
        try {
            userRefresh = (JSONObject) parseRefresh.parse(refreshResponse);
        } catch (ParseException ex) {
            ex.printStackTrace();
        }
        //Using the JSON simple library parse the string into a json object
        Long userRefreshId = (Long) userRefresh.get("id");
        String usernameRefresh = (String) userRefresh.get("username");
        String passwordRefresh = (String) userRefresh.get("password");
        String tokenRefresh = (String) userRefresh.get("token");

        System.out.println("User after refresh{" +
                "id=" + userRefreshId +
                ", username='" + usernameRefresh + '\'' +
                ", password='" + passwordRefresh + '\'' +
                ", token='" + tokenRefresh + '\'' +
                '}');


        //Store a LP with an authenticated user

        UserSureThing userSureThing = new UserSureThing(userRefreshId, usernameRefresh, passwordRefresh, tokenRefresh);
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

        String responseLPs = api.getRequest(constants.BASE_URL_LEDGER, null, null);

        JSONParser parse = new JSONParser();

        JSONObject locationProofs = null;
        try {
            locationProofs = (JSONObject) parse.parse(responseLPs);
        } catch (ParseException ex) {
            ex.printStackTrace();
        }
        JSONArray locationProofsArray = (JSONArray) locationProofs.get("LocationProofs");

        //Get the required object from the above created object
        for(int i = 0; i < locationProofsArray.size(); i++){

            JSONObject lp = (JSONObject) locationProofsArray.get(i);

            Long id = (Long) lp.get("id");
            String geolocation = (String) lp.get("geolocation");
            Long proverId = (Long) lp.get("proverId");
            Long verifierId = (Long) lp.get("verifierId");
            Long ca = (Long) lp.get("ca");
            Long timestampLong = (Long) lp.get("timestamp");
            String evidence = (String) lp.get("evidence");

            System.out.println("LocationProof{" +
                    "id=" + id +
                    ", geolocation='" + geolocation + '\'' +
                    ", proverId=" + proverId +
                    ", verifierId=" + verifierId +
                    ", ca=" + ca +
                    ", timestamp=" + new Timestamp(timestampLong) +
                    ", evidence='" + evidence + '\'' +
                    '}');
        }
    }

    public static void login_submitLP(){

        //Login Request
        //URL urlLogin = new URL("http://localhost:8081/api/v1/user");

        JSONObject user = new JSONObject();
        user.put("id", null);
        user.put("username", "Diogo");
        user.put("password", "Diogo");
        user.put("token", null);

        String loginResponse = null;
        try {
            loginResponse = api.postRequest(constants.BASE_URL_USER, user);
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
        locationProofWithAuth.put("timestamp", "2021-03-12T19:40:09.654321");
        locationProofWithAuth.put("evidence", "evidence3");
        try {
            System.out.println(api.postAuthRequest(constants.BASE_URL_VERIFIER, locationProofWithAuth, userSureThing.getToken()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    public static void submitLP(){

    }

}

