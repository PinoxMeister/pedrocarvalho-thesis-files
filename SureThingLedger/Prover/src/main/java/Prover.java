
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import com.google.type.LatLng;
import eu.surething_project.core.*;
import eu.surething_project.core.wi_fi.WiFiNetworksEvidence;
import eu.surething_project.signature.util.SignatureManager;
import eu.surething_project.core.Signature;
import eu.surething_project.signature.util.SignatureProperties;
import jdk.swing.interop.SwingInterOpUtils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.google.protobuf.util.Timestamps.fromMillis;

public class Prover {
    public static void main(String[] args) {
        Certificate cert = null;
        PublicKey publicKey = null;
        KeyPair kp = null;
        PrivateKey privateKey = null;


        try {
            FileInputStream is = new FileInputStream("src/main/resources/prover.p12");

            KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
            keystore.load(is, "prover".toCharArray());

            String alias = "proverCert";

            Key key = keystore.getKey(alias, "prover".toCharArray());
            if (key instanceof PrivateKey) {
                // Get certificate of public key
                cert = keystore.getCertificate(alias);

                // Get public key
                publicKey = cert.getPublicKey();

                // Return a key pair
                kp = new KeyPair(publicKey, (PrivateKey) key);
            }

            LocationClaim locationClaim = LocationClaim.newBuilder()
                    .setClaimId("1")
                    .setProverId("1")
                    .setLocation(Location.newBuilder()
                            .setLatLng(LatLng.newBuilder()
                                    .setLatitude(53.3)
                                    .setLongitude(85.3)
                                    .build())
                            .build())
                    .setTime(Time.newBuilder()
                            .setTimestamp(fromMillis(1))
                            .build())
                    .setEvidenceType("eu.surething_project.core.wi_fi.WiFiNetworksEvidence")
                    .setEvidence(Any.pack(WiFiNetworksEvidence.newBuilder()
                            .setId("ABC")
                            .addAps(WiFiNetworksEvidence.AP.newBuilder()
                                    .setSsid("ssid-A")
                                    .setRssi("-89")
                                    .build())
                            .build()))
                    .build();

            //Get private key from keyPair
            privateKey = kp.getPrivate();
            byte[] signatureArray = SignatureManager.sign(locationClaim.toByteArray(), privateKey);


            Random rand = new Random();
            Long randomLong = rand.nextLong();

            Signature signature = Signature.newBuilder()
                    .setCryptoAlgo("SHA256withRSA")
                    .setValue(ByteString.copyFrom(signatureArray))
                    .setNonce(randomLong).build();

            SignedLocationClaim signedLClaim = SignedLocationClaim.newBuilder()
                    .setClaim(locationClaim)
                    .setProverSignature(signature)
                    .build();

            byte[] badResponse = api.postRequest(constants.BASE_URL_VERIFIER, signedLClaim.toByteArray());
        } catch (Exception ex) {
            login_and_rest();
        }

    }

    public static void login_and_rest() {
        Certificate cert = null;
        PublicKey publicKey = null;
        KeyPair kp = null;
        PrivateKey privateKey = null;
        PublicKey ledgerPublicKey = null;


        try {
            URL ledgerCertificateUrl = new URL("https://localhost:8443/api/v1/ledger/certificate");
            HttpURLConnection connGet = (HttpURLConnection) ledgerCertificateUrl.openConnection();
            connGet.setRequestMethod("GET");
            connGet.setRequestProperty("Accept", "application/x-protobuf");
            int responseCode = connGet.getResponseCode();
            InputStream is = connGet.getInputStream();
            SureThing.CertificateProto certificateProto = SureThing.CertificateProto.parseFrom(is);
            byte[] certificateBytes = certificateProto.getCertificate().toByteArray();

            Path path = Paths.get(".\\src\\main\\resources\\ledger.crt");
            Files.write(path, certificateBytes);

            FileInputStream fin = new FileInputStream(".\\src\\main\\resources\\ledger.crt");
            CertificateFactory f = CertificateFactory.getInstance("X.509");
            X509Certificate certificate = (X509Certificate) f.generateCertificate(fin);
            ledgerPublicKey = certificate.getPublicKey();

        } catch (Exception e){
            e.printStackTrace();
        }




        SureThing.UserSureThingProto user = SureThing.UserSureThingProto.newBuilder()
                .setUsername("Diogo")
                .setPassword("Diogo")
                .build();

        SureThing.UserSureThingProto userProto = null;
        try {
            byte[] bytes = api.postRequest(constants.REGISTER, user.toByteArray());
            userProto = SureThing.UserSureThingProto.parseFrom(bytes);
            SLF4J.logger.debug("User{" +
                    "id=" + userProto.getId() +
                    ", username='" + userProto.getUsername() + '\'' +
                    ", password='" + userProto.getPassword() + '\'' +
                    ", token='" + userProto.getToken() + '\'' +
                    '}');
        } catch (IOException e) {
            e.printStackTrace();
        }


        SureThing.UserSureThingProto userRefresh = SureThing.UserSureThingProto.newBuilder()
                .setId(userProto.getId())
                .setUsername(userProto.getUsername())
                .setPassword(userProto.getPassword())
                .setToken(userProto.getToken())
                .build();

        try {
            TimeUnit.SECONDS.sleep(3);
            byte[] refreshResponseBytes = api.getAuthRequest(constants.BASE_URL_REFRESH, "id", userRefresh.getId(), userRefresh.getToken());
            userRefresh = SureThing.UserSureThingProto.parseFrom(refreshResponseBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }

        SLF4J.logger.debug("User After Refresh{" +
                "id=" + userRefresh.getId() +
                ", username='" + userRefresh.getUsername() + '\'' +
                ", password='" + userRefresh.getPassword() + '\'' +
                ", token='" + userRefresh.getToken() + '\'' +
                '}');

        try {
            FileInputStream is = new FileInputStream("src/main/resources/prover.p12");

            KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
            keystore.load(is, "prover".toCharArray());

            String alias = "proverCert";

            Key key = keystore.getKey(alias, "prover".toCharArray());
            if (key instanceof PrivateKey) {
                // Get certificate of public key
                cert = keystore.getCertificate(alias);

                // Get public key
                publicKey = cert.getPublicKey();

                // Return a key pair
                kp = new KeyPair(publicKey, (PrivateKey) key);
            }

            Random random = new Random();
            for(int i = 0; i < 1; i++){
                for (int j = 0; j < 10; j++) {
                    LocationClaim locationClaim = LocationClaim.newBuilder()
                            .setClaimId(String.valueOf(j + 1))
                            .setProverId(String.valueOf(1))
                            .setLocation(Location.newBuilder()
                                    .setLatLng(LatLng.newBuilder()
                                            .setLatitude(random.nextFloat())
                                            .setLongitude(random.nextFloat())
                                            .build())
                                    .build())
                            .setTime(Time.newBuilder()
                                    .setTimestamp(fromMillis(System.currentTimeMillis()))
                                    .build())
                            .setEvidenceType("eu.surething_project.core.wi_fi.WiFiNetworksEvidence")
                            .setEvidence(Any.pack(WiFiNetworksEvidence.newBuilder()
                                    .setId(UUID.randomUUID().toString())
                                    .addAps(WiFiNetworksEvidence.AP.newBuilder()
                                            .setSsid("ssid-" + j + 1)
                                            .setRssi(String.valueOf(random.nextFloat()))
                                            .build())
                                    .build()))
                            .build();

                    //Get private key from keyPair
                    privateKey = kp.getPrivate();
                    byte[] signatureArray = SignatureManager.sign(locationClaim.toByteArray(), privateKey);

                    //Get private key from keyPair
                    //privateKey = kp.getPrivate();
                    //Signature lpToStoreSignature = Signature.getInstance("SHA256withRSA");
                    //lpToStoreSignature.initSign(privateKey);
                    //lpToStoreSignature.update(lpToStore.toByteArray());
                    //byte[] signedLPToStore = lpToStoreSignature.sign();

                    Random rand = new Random();
                    Long randomLong = rand.nextLong();

                    Signature signature = Signature.newBuilder()
                            .setCryptoAlgo("SHA256withRSA")
                            .setValue(ByteString.copyFrom(signatureArray))
                            .setNonce(randomLong).build();

                    SignedLocationClaim signedLClaim = SignedLocationClaim.newBuilder()
                            .setClaim(locationClaim)
                            .setProverSignature(signature)
                            .build();


                    byte[] SLPT = api.postAuthRequest(constants.BASE_URL_VERIFIER, signedLClaim.toByteArray(), userRefresh.getToken());
                    SureThing.SLPTProto SLPTProto = SureThing.SLPTProto.parseFrom(SLPT);
                    SLF4J.logger.info(String.valueOf(SLPTProto));
                }
                TimeUnit.SECONDS.sleep(40);
            }



            LocationClaim locationClaim2 = LocationClaim.newBuilder()
                    .setClaimId("0")
                    .setProverId("0")
                    .setLocation(Location.newBuilder()
                            .setLatLng(LatLng.newBuilder()
                                    .setLatitude(53.3)
                                    .setLongitude(85.3)
                                    .build())
                            .build())
                    .setTime(Time.newBuilder()
                            .setTimestamp(fromMillis(1))
                            .build())
                    .setEvidenceType("eu.surething_project.core.wi_fi.WiFiNetworksEvidence")
                    .setEvidence(Any.pack(WiFiNetworksEvidence.newBuilder()
                            .setId("ABCD")
                            .addAps(WiFiNetworksEvidence.AP.newBuilder()
                                    .setSsid("ssid-B")
                                    .setRssi("-89")
                                    .build())
                            .build()))
                    .build();

            //Signature lpToStoreSignature2 = Signature.getInstance("SHA256withRSA");
            //lpToStoreSignature2.initSign(privateKey);
            //lpToStoreSignature2.update(lpToStore2.toByteArray());
            //byte[] signedLPToStore2 = lpToStoreSignature.sign();
            byte[] signatureArray2 = SignatureManager.sign(locationClaim2.toByteArray(), privateKey);

            Random rand2 = new Random();
            Long randomLong2 = rand2.nextLong();

            Signature signature2 = Signature.newBuilder()
                    .setCryptoAlgo("SHA256withRSA")
                    .setValue(ByteString.copyFrom(signatureArray2))
                    .setNonce(randomLong2).build();

            SignedLocationClaim signedLClaim2 = SignedLocationClaim.newBuilder()
                    .setClaim(locationClaim2)
                    .setProverSignature(signature2)
                    .build();


            byte[] SLPT2 = api.postAuthRequest(constants.BASE_URL_VERIFIER, signedLClaim2.toByteArray(), userRefresh.getToken());
            SureThing.SLPTProto SLPTProto2 = SureThing.SLPTProto.parseFrom(SLPT2);
            SLF4J.logger.info(String.valueOf(SLPTProto2));






            LocationClaim locationClaim3 = LocationClaim.newBuilder()
                    .setClaimId("0")
                    .setProverId("0")
                    .setLocation(Location.newBuilder()
                            .setLatLng(LatLng.newBuilder()
                                    .setLatitude(0)
                                    .setLongitude(0)
                                    .build())
                            .build())
                    .setTime(Time.newBuilder()
                            .setTimestamp(fromMillis(1))
                            .build())
                    .setEvidenceType("eu.surething_project.core.wi_fi.WiFiNetworksEvidence")
                    .setEvidence(Any.pack(WiFiNetworksEvidence.newBuilder()
                            .setId("FGH")
                            .addAps(WiFiNetworksEvidence.AP.newBuilder()
                                    .setSsid("ssid-B")
                                    .setRssi("-1")
                                    .build())
                            .build()))
                    .build();

            //Signature lpToStoreSignature2 = Signature.getInstance("SHA256withRSA");
            //lpToStoreSignature2.initSign(privateKey);
            //lpToStoreSignature2.update(lpToStore2.toByteArray());
            //byte[] signedLPToStore2 = lpToStoreSignature.sign();
            byte[] signatureArray3 = SignatureManager.sign(locationClaim3.toByteArray(), privateKey);

            Random rand3 = new Random();
            Long randomLong3 = rand3.nextLong();

            Signature signature3 = Signature.newBuilder()
                    .setCryptoAlgo("SHA256withRSA")
                    .setValue(ByteString.copyFrom(signatureArray3))
                    .setNonce(randomLong3).build();

            SignedLocationClaim signedLClaim3 = SignedLocationClaim.newBuilder()
                    .setClaim(locationClaim3)
                    .setProverSignature(signature3)
                    .build();


            byte[] SLPT3 = api.postAuthRequest(constants.BASE_URL_VERIFIER, signedLClaim3.toByteArray(), userRefresh.getToken());
            SureThing.SLPTProto SLPTProto3 = SureThing.SLPTProto.parseFrom(SLPT3);
            SLF4J.logger.info(String.valueOf(SLPTProto3));






            TimeUnit.SECONDS.sleep(120);

            byte[] auditResult = api.postAuthRequest(constants.BASE_URL_AUDITOR, SLPTProto2.toByteArray(), userRefresh.getToken());
            SureThing.AuditResultProto auditResultProto = SureThing.AuditResultProto.parseFrom(auditResult);
            System.out.println(auditResultProto);

            //Test Monitor search mechanism
            byte[] locationCertificatesBytes = api.getAuthRequest(constants.BASE_URL_MONITOR + "/verifierId", "verifierId", "1", userRefresh.getToken());
            SureThing.LocationCertificatesProto responseLCerts = SureThing.LocationCertificatesProto.parseFrom(locationCertificatesBytes);
            System.out.println("size of answer " + responseLCerts.getSignedLocationCertificateCount());

            System.out.println("VERIFIER ID = 1");
            for (int i = 0; i < responseLCerts.getSignedLocationCertificateCount(); i++) {
                SureThing.SignedLocationCertificateProto signedlCert = responseLCerts.getSignedLocationCertificate(i);
                System.out.println(String.valueOf(signedlCert));
                /*java.security.Signature signatureToVerify = java.security.Signature.getInstance("SHA256withRSA");
                signatureToVerify.initVerify(ledgerPublicKey);
                signatureToVerify.update((byte) signedlCert.getId());
                signatureToVerify.update(signedlCert.getLocationCertificate().toByteArray());
                boolean isCorrect = signatureToVerify.verify(signedlCert.getSignature().getValue().toByteArray());
                System.out.println(isCorrect);*/
                //boolean isCorrect = SignatureManager.verify(signedlCert.toByteArray(), publicKey, SignatureProperties.MESSAGE_TYPE.CERTIFICATE);
            }

            byte[] locationCertificatesEvidenceTypeBytes = api.getAuthRequest(constants.BASE_URL_MONITOR + "/evidenceType", "evidenceType", "eu.surething_project.core.wi_fi.WiFiNetworksEvidence", userRefresh.getToken());
            SureThing.LocationCertificatesProto responseLCertsEvidenceType = SureThing.LocationCertificatesProto.parseFrom(locationCertificatesEvidenceTypeBytes);
            System.out.println("size of answer " + responseLCertsEvidenceType.getSignedLocationCertificateCount());

            System.out.println("EVIDENCETYPE = eu.surething_project.core.wi_fi.WiFiNetworksEvidence");
            for (int i = 0; i < responseLCertsEvidenceType.getSignedLocationCertificateCount(); i++) {
                SureThing.SignedLocationCertificateProto signedlCert = responseLCertsEvidenceType.getSignedLocationCertificate(i);
                System.out.println(String.valueOf(signedlCert));
                /*java.security.Signature signatureToVerify = java.security.Signature.getInstance("SHA256withRSA");
                signatureToVerify.initVerify(ledgerPublicKey);
                signatureToVerify.update((byte) signedlCert.getId());
                signatureToVerify.update(signedlCert.getLocationCertificate().toByteArray());
                boolean isCorrect = signatureToVerify.verify(signedlCert.getSignature().getValue().toByteArray());
                SLF4J.logger.info(isCorrect);*/
                //boolean isCorrect = SignatureManager.verify(signedlCert.toByteArray(), publicKey, SignatureProperties.MESSAGE_TYPE.CERTIFICATE);
            }


            Time time = Time.newBuilder()
                    .setTimestamp(fromMillis(1))
                    .build();

            byte[] locationCertificatesTimeBytes = api.postAuthRequest(constants.BASE_URL_MONITOR + "/time", time.toByteArray(), userRefresh.getToken());
            SureThing.LocationCertificatesProto responseLCertsTime = SureThing.LocationCertificatesProto.parseFrom(locationCertificatesTimeBytes);
            System.out.println("size of answer " + responseLCertsTime.getSignedLocationCertificateCount());

            System.out.println("TIME = 1MS");
            for (int i = 0; i < responseLCertsTime.getSignedLocationCertificateCount(); i++) {
                SureThing.SignedLocationCertificateProto signedlCert = responseLCertsTime.getSignedLocationCertificate(i);
                System.out.println(String.valueOf(signedlCert));
                /*java.security.Signature signatureToVerify = java.security.Signature.getInstance("SHA256withRSA");
                signatureToVerify.initVerify(ledgerPublicKey);
                signatureToVerify.update((byte) signedlCert.getId());
                signatureToVerify.update(signedlCert.getLocationCertificate().toByteArray());
                boolean isCorrect = signatureToVerify.verify(signedlCert.getSignature().getValue().toByteArray());
                SLF4J.logger.info(isCorrect);*/
                //boolean isCorrect = SignatureManager.verify(signedlCert.toByteArray(), publicKey, SignatureProperties.MESSAGE_TYPE.CERTIFICATE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

