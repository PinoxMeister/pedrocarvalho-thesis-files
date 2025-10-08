package pt.ulisboa.tecnico.surething.monitor;

import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import eu.surething_project.core.LocationVerification;
import eu.surething_project.core.Signature;
import eu.surething_project.core.SureThing;
import eu.surething_project.core.Time;
import eu.surething_project.signature.util.SignatureManager;
import jdk.swing.interop.SwingInterOpUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.io.FileInputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class MonitorService {
    private Certificate cert = null;
    private PublicKey publicKey = null;
    private KeyPair kp = null;
    private PrivateKey privateKey = null;
    private final LocationProofRepository locationProofRepository;
    private SureThing.SignedTreeHeadProto STH = SureThing.SignedTreeHeadProto.newBuilder().build();
    private int lastLPIndexSaved = 0;
    private List<SureThing.SignedLocationCertificateProto> locationCertificates = new ArrayList<>();

    public SureThing.SignedTreeHeadProto getSTH() {
        return STH;
    }

    public void setSTH(SureThing.SignedTreeHeadProto STH) {
        this.STH = STH;
    }

    @Autowired
    public MonitorService(LocationProofRepository locationProofRepository) {
        this.locationProofRepository = locationProofRepository;
    }

    public byte[] getSHA(String input) throws NoSuchAlgorithmException
    {
        // Static getInstance method is called with hashing SHA
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // digest() method called
        // to calculate message digest of an input
        // and return array of byte
        return md.digest(input.getBytes(StandardCharsets.UTF_8));
    }

    public String toHexString(byte[] hash)
    {
        // Convert byte array into signum representation
        BigInteger number = new BigInteger(1, hash);

        // Convert message digest into hex value
        StringBuilder hexString = new StringBuilder(number.toString(16));

        // Pad with leading zeros
        while (hexString.length() < 32)
        {
            hexString.insert(0, '0');
        }

        return hexString.toString();
    }

    public String MTHCaller(List<SureThing.SignedLocationCertificateProto> entries){
        StringBuilder list = new StringBuilder();
        for(SureThing.SignedLocationCertificateProto lp: entries){
            SLF4J.logger.info(String.valueOf(lp));
        }
        return merkleTreeHead(entries);
    }

    public String merkleTreeHead(List<SureThing.SignedLocationCertificateProto> entries){
        String originalString = "";
        String result = "";
        try{
            if(entries.size() == 0){
                //SLF4J.logger.info(getSHA(originalString).length);
                result = toHexString(getSHA(originalString));
            } else if(entries.size() == 1){
                byte[] bytes0 = new byte[] { (byte)0x00 };
                String string0 = new String(bytes0, StandardCharsets.UTF_8);
                //SLF4J.logger.info("string0: " + string0);
                originalString = string0 + entries.get(0);
                //SLF4J.logger.info(getSHA(originalString).length);
                result = toHexString(getSHA(originalString));
            } else{
                int k = 1;
                while(k < entries.size()){
                    k = 2*k;
                }
                k = k/2;
                byte[] bytes1 = new byte[] { (byte)0x01 };
                String string1 = new String(bytes1, StandardCharsets.UTF_8);
                //SLF4J.logger.info("string1: " + string1);
                originalString = string1 + merkleTreeHead(entries.subList(0, k)) + merkleTreeHead(entries.subList(k, entries.size()));
                //SLF4J.logger.info(getSHA(originalString).length);
                result = toHexString(getSHA(originalString));
            }
        } catch(NoSuchAlgorithmException e){
            System.out.println("Exception thrown for incorrect algorithm: " + e);
        }
        return result;
    }

    public byte[] signLocationCertificate(eu.surething_project.core.LocationCertificate locationCertificate){
        byte[] SLC = null;
            try {
                if(cert == null && publicKey == null && kp == null && privateKey == null) {
                    FileInputStream is = new FileInputStream("src/main/resources/monitor.p12");

                    KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
                    keystore.load(is, "monitor".toCharArray());

                    String alias = "monitorCert";

                    Key key = keystore.getKey(alias, "monitor".toCharArray());
                    if (key instanceof PrivateKey) {
                        // Get certificate of public key
                        cert = keystore.getCertificate(alias);

                        // Get public key
                        publicKey = cert.getPublicKey();

                        // Return a key pair
                        kp = new KeyPair(publicKey, (PrivateKey) key);
                    }


                    //Get private key from keyPair
                    privateKey = kp.getPrivate();
                }

                //Signature MTHSignature = Signature.getInstance("SHA256withRSA");
                //MTHSignature.initSign(privateKey);
                //MTHSignature.update(MTH.toByteArray());
                //STH = MTHSignature.sign();
                SLC = SignatureManager.sign(locationCertificate.toByteArray(), privateKey);
            } catch (Exception e) {
                e.printStackTrace();
            }
        return SLC;
    }


    public SureThing.LocationCertificatesProto getLocationProofsByVerifierId(String verifierId) {
        SureThing.LocationCertificatesProto.Builder locationCertificatesProtoBuilder = SureThing.LocationCertificatesProto.newBuilder();
        try {
            List<SignedLocationCertificate> signedLocationCertificates = locationProofRepository.findAll();
            for (SignedLocationCertificate signedLCert : signedLocationCertificates) {
                if (signedLCert.getLocationCertificate().getVerifierId().equals(verifierId)) {
                    LocationVerification locationVerification = LocationVerification.newBuilder()
                            .setVerifierId(signedLCert.getLocationCertificate().getVerifierId())
                            .setClaimId(signedLCert.getLocationCertificate().getClaimId())
                            .addAllEndorsementIds(signedLCert.getLocationCertificate().getEndorsementIds())
                            .setTime(Time.parseFrom(signedLCert.getLocationCertificate().getTime()))
                            .setEvidenceType(signedLCert.getLocationCertificate().getEvidenceType())
                            .setEvidence(Any.parseFrom(signedLCert.getLocationCertificate().getEvidence())).build();


                    eu.surething_project.core.LocationCertificate locationCertificate = eu.surething_project.core.LocationCertificate.newBuilder()
                            .setVerification(locationVerification)
                            .setVerifierSignature(Signature.parseFrom(signedLCert.getLocationCertificate().getVerifierSignature())).build();


                    byte[] signedLCertArray = signLocationCertificate(locationCertificate);
                    Random randomLCert = new Random();
                    Signature LCertSignature = Signature.newBuilder()
                            .setCryptoAlgo("SHA256withRSA")
                            .setValue(ByteString.copyFrom(signedLCertArray))
                            .setNonce(randomLCert.nextLong()).build();

                    SureThing.SignedLocationCertificateProto signedLocationCertificateProto = SureThing.SignedLocationCertificateProto.newBuilder()
                            .setLocationCertificate(locationCertificate)
                            .setId(signedLCert.getId())
                            .setSignature(LCertSignature).build();

                    locationCertificatesProtoBuilder.addSignedLocationCertificate(signedLocationCertificateProto);
                }
            }
        } catch(Exception e)
        {
            e.printStackTrace();
        }
        SureThing.LocationCertificatesProto locationProofsProto = locationCertificatesProtoBuilder.build();
        return locationProofsProto;
    }

    public SureThing.LocationCertificatesProto getLocationProofsByEvidenceType(String evidenceType) {
        SureThing.LocationCertificatesProto.Builder locationCertificatesProtoBuilder = SureThing.LocationCertificatesProto.newBuilder();
        try {
            List<SignedLocationCertificate> signedLocationCertificates = locationProofRepository.findAll();
            for (SignedLocationCertificate signedLCert : signedLocationCertificates) {
                if (signedLCert.getLocationCertificate().getEvidenceType().equals(evidenceType)) {
                    LocationVerification locationVerification = LocationVerification.newBuilder()
                            .setVerifierId(signedLCert.getLocationCertificate().getVerifierId())
                            .setClaimId(signedLCert.getLocationCertificate().getClaimId())
                            .addAllEndorsementIds(signedLCert.getLocationCertificate().getEndorsementIds())
                            .setTime(Time.parseFrom(signedLCert.getLocationCertificate().getTime()))
                            .setEvidenceType(signedLCert.getLocationCertificate().getEvidenceType())
                            .setEvidence(Any.parseFrom(signedLCert.getLocationCertificate().getEvidence())).build();


                    eu.surething_project.core.LocationCertificate locationCertificate = eu.surething_project.core.LocationCertificate.newBuilder()
                            .setVerification(locationVerification)
                            .setVerifierSignature(Signature.parseFrom(signedLCert.getLocationCertificate().getVerifierSignature())).build();


                    byte[] signedLCertArray = signLocationCertificate(locationCertificate);
                    Random randomLCert = new Random();
                    Signature LCertSignature = Signature.newBuilder()
                            .setCryptoAlgo("SHA256withRSA")
                            .setValue(ByteString.copyFrom(signedLCertArray))
                            .setNonce(randomLCert.nextLong()).build();

                    SureThing.SignedLocationCertificateProto signedLocationCertificateProto = SureThing.SignedLocationCertificateProto.newBuilder()
                            .setLocationCertificate(locationCertificate)
                            .setId(signedLCert.getId())
                            .setSignature(LCertSignature).build();

                    locationCertificatesProtoBuilder.addSignedLocationCertificate(signedLocationCertificateProto);
                }
            }
        } catch(Exception e)
        {
            e.printStackTrace();
        }
        SureThing.LocationCertificatesProto locationProofsProto = locationCertificatesProtoBuilder.build();
        return locationProofsProto;
    }

    public void storeLocationProofs(SureThing.LogContentsProto logContents){
        for(int i=this.lastLPIndexSaved; i < logContents.getSignedLocationCertificates().getSignedLocationCertificateCount(); i++){
            SureThing.SignedLocationCertificateProto signedLp = logContents.getSignedLocationCertificates().getSignedLocationCertificate(i);

            this.locationCertificates.add(signedLp);

            LocationCertificate lpToStore = new LocationCertificate(signedLp.getLocationCertificate().getVerification().getVerifierId(),
                    signedLp.getLocationCertificate().getVerification().getClaimId(), signedLp.getLocationCertificate().getVerification().getEndorsementIdsList(),
                    signedLp.getLocationCertificate().getVerification().getTime().toByteArray(), signedLp.getLocationCertificate().getVerification().getEvidenceType(),
                    signedLp.getLocationCertificate().getVerification().getEvidence().toByteArray(), signedLp.getLocationCertificate().getVerifierSignature().toByteArray());

            Signature lpToStoreSignature = signedLp.getSignature();
            SignedLocationCertificate signedLocationCertificate = new SignedLocationCertificate(lpToStore, lpToStoreSignature.toByteArray());

            //LocationCertificate lpToStore = new LocationCertificate(signedLp.getLp().getGeolocation(), signedLp.getLp().getProverId(), signedLp.getLp().getVerifierId(), signedLp.getLp().getCa(), signedLp.getLp().getTimestamp(), signedLp.getLp().getEvidence());
            //byte[] signature = signedLp.getSignature().toByteArray();
            //SignedLocationProof signedLocationProof = new SignedLocationProof(lpToStore, signature);
            locationProofRepository.save(signedLocationCertificate);
        }
        this.lastLPIndexSaved = logContents.getSignedLocationCertificates().getSignedLocationCertificateCount();
        SLF4J.logger.info("THIS.LASTLPINDEXSAVED");
        SLF4J.logger.info(String.valueOf(this.lastLPIndexSaved));
        //COMPARE WITH THE EXISTENT STH AND ASK FOR A CONSISTENCY PROOF BEFORE SWAPPING
        this.STH = logContents.getSTH();
    }

    public SureThing.LocationCertificatesProto getLocationProofsByTime(Time time) {
        SureThing.LocationCertificatesProto.Builder locationCertificatesProtoBuilder = SureThing.LocationCertificatesProto.newBuilder();
        try {
            List<SignedLocationCertificate> signedLocationCertificates = locationProofRepository.findAll();
            for (SignedLocationCertificate signedLCert : signedLocationCertificates) {
                if (Arrays.equals(signedLCert.getLocationCertificate().getTime(),time.toByteArray())) {
                    SLF4J.logger.info("TIMES ARE EQUAL");
                    LocationVerification locationVerification = LocationVerification.newBuilder()
                            .setVerifierId(signedLCert.getLocationCertificate().getVerifierId())
                            .setClaimId(signedLCert.getLocationCertificate().getClaimId())
                            .addAllEndorsementIds(signedLCert.getLocationCertificate().getEndorsementIds())
                            .setTime(Time.parseFrom(signedLCert.getLocationCertificate().getTime()))
                            .setEvidenceType(signedLCert.getLocationCertificate().getEvidenceType())
                            .setEvidence(Any.parseFrom(signedLCert.getLocationCertificate().getEvidence())).build();


                    eu.surething_project.core.LocationCertificate locationCertificate = eu.surething_project.core.LocationCertificate.newBuilder()
                            .setVerification(locationVerification)
                            .setVerifierSignature(Signature.parseFrom(signedLCert.getLocationCertificate().getVerifierSignature())).build();


                    byte[] signedLCertArray = signLocationCertificate(locationCertificate);
                    Random randomLCert = new Random();
                    Signature LCertSignature = Signature.newBuilder()
                            .setCryptoAlgo("SHA256withRSA")
                            .setValue(ByteString.copyFrom(signedLCertArray))
                            .setNonce(randomLCert.nextLong()).build();

                    SureThing.SignedLocationCertificateProto signedLocationCertificateProto = SureThing.SignedLocationCertificateProto.newBuilder()
                            .setLocationCertificate(locationCertificate)
                            .setId(signedLCert.getId())
                            .setSignature(LCertSignature).build();

                    locationCertificatesProtoBuilder.addSignedLocationCertificate(signedLocationCertificateProto);
                }
            }
        } catch(Exception e)
        {
            e.printStackTrace();
        }
        SureThing.LocationCertificatesProto locationProofsProto = locationCertificatesProtoBuilder.build();
        return locationProofsProto;
    }

    public SureThing.MTHCheck getMTHStatus(SureThing.SignedTreeHeadProto STH) {
        SureThing.ConsistencyProofResultProto consistencyProofResult = SureThing.ConsistencyProofResultProto.newBuilder().build();
        SureThing.MTHCheck mthCheck = null;
        try {
            if (this.STH.getMth().getTreeSize() >= STH.getMth().getTreeSize() && this.getSTH().getMth().getTimestamp() >= STH.getMth().getTimestamp()) {
                SLF4J.logger.info("entered here, going to ask for consistency proof");
                SLF4J.logger.info("STH1: " + STH);
                SLF4J.logger.info("STH2: " + this.STH);
                URL consistencyProofUrl = new URL("https://localhost:8443/api/v1/ledger/consistency-proof");

                HttpURLConnection connPost = (HttpURLConnection) consistencyProofUrl.openConnection();

                connPost.setRequestMethod("POST");
                connPost.setRequestProperty("Content-Type", "application/x-protobuf");
                connPost.setRequestProperty("Accept", "application/x-protobuf");
                connPost.setDoOutput(true);
                connPost.connect();

                SureThing.ConsistencyProofRequestProto consistencyProofRequest = SureThing.ConsistencyProofRequestProto.newBuilder()
                        .setSth1(STH)
                        .setSth2(this.STH).build();

                OutputStream os = connPost.getOutputStream();
                os.write(consistencyProofRequest.toByteArray());
                os.flush();
                os.close();
                //int responseCode = connPost.getResponseCode();
                //InputStream is = connPost.getInputStream();

                consistencyProofResult = SureThing.ConsistencyProofResultProto.parseFrom(connPost.getInputStream());
                System.out.println("CONSISTENCY PROOF HASHES: " + consistencyProofResult.getConsistencyProofHashesList());
                if((this.STH.getMth().getTreeSize() == STH.getMth().getTreeSize() && consistencyProofResult.getConsistencyProofHashesList().size() == 0) || (this.STH.getMth().getTreeSize() > STH.getMth().getTreeSize() && consistencyProofResult.getConsistencyProofHashesList().size() > 0)) {
                    mthCheck = SureThing.MTHCheck.newBuilder().setIsMTHEqual(true).build();
                } else{
                    mthCheck = SureThing.MTHCheck.newBuilder().setIsMTHEqual(false).build();
                }
            }
        } catch(Exception e){
            e.printStackTrace();
        }

        return mthCheck;
    }
}
