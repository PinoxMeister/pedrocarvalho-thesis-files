package pt.ulisboa.tecnico.surething.verifier;

import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import eu.surething_project.core.*;
import eu.surething_project.core.Signature;
import eu.surething_project.signature.util.SignatureManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.*;
import java.security.cert.Certificate;
import java.util.Random;


@Service
public class VerifierService {

    @Value("${ledger.port}")
    private int ledgerPort;

    @Value("${verifier.id}")
    private int verifierId;

    private Certificate cert = null;
    private PublicKey publicKey = null;
    private KeyPair kp = null;
    private PrivateKey privateKey = null;

    public SureThing.SLPTProto storeNewLP(SignedLocationClaim signedLClaim) {
        try {
            if(cert == null && publicKey == null && kp == null && privateKey == null) {
                FileInputStream is = new FileInputStream("src/main/resources/verifier.p12");

                KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
                keystore.load(is, "verifier".toCharArray());

                String alias = "verifierCert";

                Key key = keystore.getKey(alias, "verifier".toCharArray());
                if (key instanceof PrivateKey) {
                    // Get certificate of public key
                    cert = keystore.getCertificate(alias);

                    // Get public key
                    publicKey = cert.getPublicKey();

                    // Return a key pair
                    kp = new KeyPair(publicKey, (PrivateKey) key);
                }

                privateKey = kp.getPrivate();
            }

            LocationVerification locationVerification  = LocationVerification.newBuilder()
                    .setVerifierId (String.valueOf(verifierId))
                    .setClaimId (signedLClaim.getClaim().getClaimId())
                    .setTime(signedLClaim.getClaim().getTime())
                    .setEvidenceType(signedLClaim.getClaim().getEvidenceType())
                    .setEvidence(signedLClaim.getClaim().getEvidence()).build();

            byte[] signatureByteArray = SignatureManager.sign(locationVerification.toByteArray(), privateKey);
            Random random = new Random();

            Signature signature = Signature.newBuilder()
                    .setCryptoAlgo("SHA256withRSA")
                    .setValue(ByteString.copyFrom(signatureByteArray))
                    .setNonce(random.nextLong()).build();
            LocationCertificate locationCertificate = LocationCertificate.newBuilder()
                    .setVerification(locationVerification)
                    .setVerifierSignature(signature).build();

            URL url = new URL("https://localhost:" + ledgerPort + "/api/v1/ledger");

            HttpURLConnection connPost = (HttpURLConnection) url.openConnection();

            connPost.setRequestMethod("POST");
            connPost.setRequestProperty("Content-Type", "application/x-protobuf");
            connPost.setRequestProperty("Accept", "application/x-protobuf");
            connPost.setDoOutput(true);
            connPost.connect();
            SLF4J.logger.info(String.valueOf(locationCertificate));


            OutputStream os = connPost.getOutputStream();
            os.write(locationCertificate.toByteArray());
            os.flush();
            os.close();
            //int responseCode = connPost.getResponseCode();
            //InputStream is = connPost.getInputStream();

            SureThing.SLPTProto SLPT = SureThing.SLPTProto.parseFrom(connPost.getInputStream());
            SLF4J.logger.info(String.valueOf(SLPT));
            return SLPT;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
