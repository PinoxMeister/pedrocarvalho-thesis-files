package pt.ulisboa.tecnico.surething.client.tasks;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.TextView;

import org.w3c.dom.Text;

import java.io.IOException;

import pt.ulisboa.tecnico.surething.client.utils.Constants;
import pt.ulisboa.tecnico.surething.client.utils.SaveSharedPreference;
import pt.ulisboa.tecnico.surething.client.utils.api;
import pt.ulisboa.tecnico.surethingcore.SureThing;

public class LoginTask extends AsyncTask<SureThing.UserSureThingProto, Void, SureThing.UserSureThingProto> {

    private Context context;
    TextView errorTextView;
    Class futureActivity;

    public LoginTask(Context context, TextView view, Class future){
        this.context = context;
        futureActivity = future;
        errorTextView = view;
    }

    @Override
    protected SureThing.UserSureThingProto doInBackground(SureThing.UserSureThingProto... user) {
        byte[] bytes;
        try {
            Log.d("atoa", Constants.LOGIN);
            bytes = api.postRequest(Constants.LOGIN, user[0].toByteArray());
            SureThing.UserSureThingProto userProto = SureThing.UserSureThingProto.parseFrom(bytes);
            return userProto;
        } catch (IOException e) {
            e.printStackTrace();
        }


            /*JSONObject userJson;
            try {
                userJson = new JSONObject(loginResponse);
                return new UserSureThing(((Number) userJson.get("id")).longValue(), (String) userJson.get("username"), (String) userJson.get("password"), (String) userJson.get("token"));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return null;*/
        //return null;
        return null;
    }

    @Override
    protected void onPostExecute(SureThing.UserSureThingProto user) {
        if(user.getUsername().equals("") && user.getPassword().equals("") && user.getId() == 0 && user.getToken().equals("")){
            errorTextView.setText("Your credentials are incorrect");
        }
        else{
            SaveSharedPreference.setPrefUser(context, user.getUsername(), user.getToken());
            Intent intent = new Intent(context, futureActivity);
            context.startActivity(intent);
        }
    }
}
