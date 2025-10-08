import org.json.simple.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class api {


    public static HttpURLConnection makePOSTRequest(String type, String URL, JSONObject jsonObject) throws IOException {

        URL url = new URL(URL);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestMethod(type);
        connection.setRequestProperty("Content-Type", "application/json; utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        connection.connect();

        if(jsonObject != null){
            OutputStream os = connection.getOutputStream();
            os.write(jsonObject.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
        }

        return connection;

    }

    public static HttpURLConnection makeAuthPOSTRequest(String type, String URL, JSONObject jsonObject, String token) throws IOException {

        URL url = new URL(URL);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestProperty ("Authorization", token);
        connection.setRequestMethod(type);
        connection.setRequestProperty("Content-Type", "application/json; utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        connection.connect();

        if(jsonObject != null){
            System.out.println("JSON object a ser enviado");
            System.out.println(jsonObject.toJSONString());
            OutputStream os = connection.getOutputStream();
            os.write(jsonObject.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
        }

        return connection;

    }

    public static HttpURLConnection makeGETRequest(String URL, String name, Object parameter) throws IOException {



        URL url = new URL(URL + "?" + name + "=" + parameter);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setRequestProperty("Content-Type", "application/json; utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        connection.connect();

        return connection;

    }

    public static HttpURLConnection makeAuthGETRequest(String URL, String name, Object parameter, String token) throws IOException {

        URL url;
        if(parameter != null){
            url = new URL(URL + "?" + name + "=" + parameter);
        }
        else{
            url = new URL(URL); //no parameters
        }

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setRequestProperty ("Authorization", token);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Content-Type", "application/json; utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        connection.connect();

        return connection;

    }

    public static String readResponse(HttpURLConnection connection) throws IOException {
        StringBuilder responseGet = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
        String responseLine;
        while ((responseLine = br.readLine()) != null) {
            responseGet.append(responseLine.trim());
        }
        System.out.println("RESPONSE OF GET REQ: " + responseGet.toString());
        return responseGet.toString();
    }


    public static String getRequest(String URL, String name, Object parameter){

        HttpURLConnection connection;
        try {
            connection = makeGETRequest(URL, name, parameter);

            int responseCode = connection.getResponseCode();

            if (responseCode != 200 && responseCode != 302) {
                throw new RuntimeException("HttpResponseCode: " + responseCode);
            } else if(responseCode == 302){
                String newURL = connection.getHeaderField("location");
                connection = makeGETRequest(newURL, name, parameter);
            }
            return readResponse(connection);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getAuthRequest(String URL, String name, Object parameter, String token){

        HttpURLConnection connection;
        try {
            connection = makeAuthGETRequest(URL, name, parameter, token);

            int responseCode = connection.getResponseCode();

            if (responseCode != 200 && responseCode != 302) {
                throw new RuntimeException("HttpResponseCode: " + responseCode);
            } else if(responseCode == 302){
                String newURL = connection.getHeaderField("location");
                System.out.println("NEW URL WHERE BUG: " + newURL);
                connection = makeAuthGETRequest(newURL, null, null, token);
            }
            return readResponse(connection);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String postRequest(String URL, JSONObject jsonObject) throws IOException {

        HttpURLConnection connection;

        connection = makePOSTRequest("POST", URL, jsonObject);

        int responseCode = connection.getResponseCode();

        if (responseCode != 200 && responseCode != 302) {
            throw new RuntimeException("HttpResponseCode: " + responseCode);
        } else if(responseCode == 302){
            String newURL = connection.getHeaderField("location");
            System.out.println("NEW URL: " + newURL);
            connection = makePOSTRequest("POST", newURL, jsonObject);
        }
        return readResponse(connection);
    }

    public static String postAuthRequest(String URL, JSONObject jsonObject, String token) throws IOException {

        HttpURLConnection connection;

        connection = makeAuthPOSTRequest("POST", URL, jsonObject, token);

        int responseCode = connection.getResponseCode();

        if (responseCode != 200 && responseCode != 302) {
            throw new RuntimeException("HttpResponseCode: " + responseCode);
        } else if(responseCode == 302){
            String newURL = connection.getHeaderField("location");
            System.out.println("NEW URL TO STORE LP: " + newURL);
            connection = makeAuthPOSTRequest("POST", newURL, jsonObject, token);
        }
        return readResponse(connection);
    }

}

