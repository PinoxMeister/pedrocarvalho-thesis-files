package pt.ulisboa.tecnico.surething.client.tasks;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.widget.TextView;

import java.io.IOException;

import pt.ulisboa.tecnico.surething.client.utils.Constants;
import pt.ulisboa.tecnico.surething.client.utils.SaveSharedPreference;
import pt.ulisboa.tecnico.surething.client.utils.api;
import pt.ulisboa.tecnico.surethingcore.SureThing;

public class RegisterTask extends AsyncTask<SureThing.UserSureThingProto, Void, SureThing.UserSureThingProto> {

    private Context context;
    TextView errorTextView;
    Class futureActivity;

    public RegisterTask(Context context, TextView view, Class future){
        this.context = context;
        futureActivity = future;
        errorTextView = view;
    }

    @Override
    protected SureThing.UserSureThingProto doInBackground(SureThing.UserSureThingProto... user) {
        byte[] bytes;
        try {
            Log.d("atoa", Constants.REGISTER);
            bytes = api.postRequest(Constants.REGISTER, user[0].toByteArray());
            SureThing.UserSureThingProto userProto = SureThing.UserSureThingProto.parseFrom(bytes);
            return userProto;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    protected void onPostExecute(SureThing.UserSureThingProto user) {

        if(user.getUsername().equals("") && user.getPassword().equals("") && user.getId() == 0 && user.getToken().equals("")){
            errorTextView.setText("Username already in use");
        }
        else{
            SaveSharedPreference.setPrefUser(context, user.getUsername(), user.getToken());
            Intent intent = new Intent(context, futureActivity);
            context.startActivity(intent);
        }
    }
}
