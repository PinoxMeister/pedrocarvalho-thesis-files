package pt.ulisboa.tecnico.surething.prover.activities;

import androidx.appcompat.app.AppCompatActivity;
import pt.ulisboa.tecnico.surething.prover.R;
import pt.ulisboa.tecnico.surething.prover.utils.Constants;
import pt.ulisboa.tecnico.surething.prover.utils.SaveSharedPreference;
import pt.ulisboa.tecnico.surething.prover.utils.api;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.surething.proto.SureThingEntities;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.sql.Timestamp;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SureThingEntities.LocationProofProto lp1 = SureThingEntities.LocationProofProto.newBuilder()
                .setGeolocation("IST")
                .setProverId(20)
                .setVerifierId(40)
                .setCa(60)
                .setTimestamp(System.currentTimeMillis())
                .setEvidence("evidence1")
                .build();

        SureThingEntities.LocationProofProto lp2 = SureThingEntities.LocationProofProto.newBuilder()
                .setGeolocation("INESC")
                .setProverId(22)
                .setVerifierId(42)
                .setCa(62)
                .setTimestamp(System.currentTimeMillis())
                .setEvidence("evidence2")
                .build();

        Button btn_lp1 = findViewById(R.id.btn_lp1);
        btn_lp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SubmitLPTask task = new SubmitLPTask();
                task.execute(lp1);
            }
        });

        Button btn_lp2 = findViewById(R.id.btn_lp2);
        btn_lp2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SubmitLPTask task = new SubmitLPTask();
                task.execute(lp2);
            }
        });

        Button btn_get = findViewById(R.id.btn_getLPs);
        EditText id = findViewById(R.id.editText_id);
        btn_get.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GetLPTask task1 = new GetLPTask();
                task1.execute(Long.parseLong(id.getText().toString()));
            }
        });
    }
    public String postLocationProof(SureThingEntities.LocationProofProto lp){
        byte[] response = api.postAuthRequest(Constants.BASE_URL_VERIFIER, lp.toByteArray(), SaveSharedPreference.getPrefToken(MainActivity.this));
        return response.toString();
    }

    public class SubmitLPTask extends AsyncTask<SureThingEntities.LocationProofProto, Void, String> {
        @Override
        protected String doInBackground(SureThingEntities.LocationProofProto... lp) {

            return postLocationProof(lp[0]);
        }

        @Override
        protected void onPostExecute(String response) {
            Log.d("aiai", response);
        }
    }

    public class GetLPTask extends AsyncTask<Long, Void, byte[]> {
        @Override
        protected byte[] doInBackground(Long... ids) {
            Log.d("doinbackground", "doinbackground");
            return api.getRequest(Constants.BASE_URL_LEDGER, "id", ids[0]);
        }

        @Override
        protected void onPostExecute(byte[] response) {
            ObjectInputStream ois = null;
            try {
                ois = new ObjectInputStream(new ByteArrayInputStream(response));
                SureThingEntities.LocationProofProto proto =
                        (SureThingEntities.LocationProofProto) ois.readObject();
                Log.d("LPS", proto.toString());

            } catch (IOException e) {
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            } finally {
                try {
                    ois.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }


        }
    }
}