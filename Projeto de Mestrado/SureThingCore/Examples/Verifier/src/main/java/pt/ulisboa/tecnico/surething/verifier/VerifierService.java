package pt.ulisboa.tecnico.surething.verifier;

import org.hibernate.cfg.Environment;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pt.ulisboa.tecnico.surething.verifier.proto.SureThingEntities;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

@Service
public class VerifierService {

    @Value("${ledger.port}")
    private int ledgerPort;

    public void storeNewLP(SureThingEntities.LocationProofProto lp) {
        try {
            System.out.println(ledgerPort);
            URL url = new URL("https://localhost:" + ledgerPort + "/api/v1/ledger");

            HttpURLConnection connPost = (HttpURLConnection) url.openConnection();

            connPost.setRequestMethod("POST");
            //CHANGED THIS LINE TO X-PROTOBUF BUT IT DOES NOT WORK STILL
            connPost.setRequestProperty("Content-Type", "application/x-protobuf");
            connPost.setRequestProperty("Accept", "application/x-protobuf");
            connPost.setDoOutput(true);
            connPost.connect();
            System.out.println(lp);
            /*JSONObject locationProof = new JSONObject();
            locationProof.put("geolocation", lpProto.getGeolocation());
            locationProof.put("proverId", lpProto.getProverId());
            locationProof.put("verifierId", lpProto.getVerifierId());
            locationProof.put("ca", lpProto.getCa());
            locationProof.put("timestamp", lpProto.getTimestamp());
            locationProof.put("evidence", lpProto.getEvidence());*/


            OutputStream os = connPost.getOutputStream();
            os.write(lp.toByteArray());
            os.flush();
            os.close();
            int responseCode = connPost.getResponseCode();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
