package pt.ulisboa.tecnico.surething.auditor;

import com.google.protobuf.ProtocolStringList;
import eu.surething_project.core.LocationCertificate;
import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.io.FileInputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuditorService {
    private final LocationProofRepository locationProofRepository;
    private SureThing.SignedTreeHeadProto STH = SureThing.SignedTreeHeadProto.newBuilder().build();
    private int counter = 0;


    public SureThing.SignedTreeHeadProto getSTH() {
        return STH;
    }

    public void setSTH(SureThing.SignedTreeHeadProto STH) {
        this.STH = STH;
    }

    @Autowired
    public AuditorService(LocationProofRepository locationProofRepository) {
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

    public List<String> PATH(Long position, List<SureThing.SignedLocationCertificateProto> entries){
        //position refers to the position in tree starting at 0
        List<String> returnList = new ArrayList<>();
        if(entries.size() == 1){
            return returnList;
        } else if(entries.size() > 1){
            List<String> temporaryList = new ArrayList<>();
            int k = 1;
            while(k < entries.size()){
                k = 2*k;
            }
            k = k/2;
            if(position < k){
                temporaryList.add(MTHCaller(entries.subList(k, entries.size())));
                returnList.addAll(PATH(position, entries.subList(0, k)));
                returnList.addAll(temporaryList);
            } else{
                temporaryList.add(MTHCaller(entries.subList(0, k)));
                returnList.addAll(PATH(position - k, entries.subList(k, entries.size())));
                returnList.addAll(temporaryList);
            }
        }
        return returnList;
    }

    public SureThing.AuditResultProto getAuditProof(SureThing.SLPTProto slpt) {
        SLF4J.logger.info(String.valueOf(slpt));

        SureThing.AuditRequestProto auditRequest = SureThing.AuditRequestProto.newBuilder()
                .setSlpt(slpt)
                .setTreeSize(this.STH.getMth().getTreeSize()).build();
        SLF4J.logger.info("TREE SIZE IS EQUAL TO " + this.STH.getMth().getTreeSize());

        try {
            URL url = new URL("https://localhost:8443/api/v1/ledger/audit-proof");

            HttpURLConnection connPost = (HttpURLConnection) url.openConnection();

            connPost.setRequestMethod("POST");
            connPost.setRequestProperty("Content-Type", "application/x-protobuf");
            connPost.setRequestProperty("Accept", "application/x-protobuf");
            connPost.setDoOutput(true);
            connPost.connect();


            OutputStream os = connPost.getOutputStream();
            os.write(auditRequest.toByteArray());
            os.flush();
            os.close();
            //int responseCode = connPost.getResponseCode();
            //InputStream is = connPost.getInputStream();

            SureThing.AuditResultProto auditResultLog = SureThing.AuditResultProto.parseFrom(connPost.getInputStream());
            SureThing.SignedTreeHeadProto sth = auditResultLog.getSTH();
            SureThing.MerkleTreeHeadProto mth = sth.getMth();
            SLF4J.logger.info(String.valueOf(auditResultLog));
            //Get Public key from the ledger
            FileInputStream fin = new FileInputStream(".\\src\\main\\resources\\ledger.crt");
            CertificateFactory f = CertificateFactory.getInstance("X.509");
            X509Certificate certificate = (X509Certificate) f.generateCertificate(fin);
            PublicKey pk = certificate.getPublicKey();
            SLF4J.logger.info(String.valueOf(pk));

            Signature signatureToVerify = Signature.getInstance("SHA256withRSA");
            signatureToVerify.initVerify(pk);
            signatureToVerify.update(mth.toByteArray());
            boolean isCorrect = signatureToVerify.verify(sth.getSignature().getValue().toByteArray());
            if(!isCorrect){
                throw new Exception();
            }

            ProtocolStringList auditPathProto = auditResultLog.getAuditPathList();
            List<String> auditPath = new ArrayList<>();
            for(String s: auditPathProto){
                auditPath.add(s);
            }

            SureThing.SignedLocationCertificateProto lp = slpt.getSignedLocationCertificate();
            List<SureThing.SignedLocationCertificateProto> locationProofsProto = auditResultLog.getSignedLocationCertificates().getSignedLocationCertificateList();
            Long leafIndex = auditResultLog.getLeafIndex();
            SureThing.SignedLocationCertificateProto lpToVerify = locationProofsProto.get((leafIndex.intValue()));


            LocationCertificate locationCertificateProver = lp.getLocationCertificate();
            LocationCertificate locationCertificateLedger = lpToVerify.getLocationCertificate();
            eu.surething_project.core.Signature proverVerifierSignature = lp.getLocationCertificate().getVerifierSignature();
            eu.surething_project.core.Signature ledgerVerifierSignature = lpToVerify.getLocationCertificate().getVerifierSignature();
            eu.surething_project.core.Signature locationCertificateProverSignature = lp.getSignature();
            eu.surething_project.core.Signature locationCertificateLedgerSignature = lpToVerify.getSignature();
            boolean equalIDs = lp.getId() == lpToVerify.getId();

            boolean equalLCerts = locationCertificateProver.getVerification().getVerifierId().equals(locationCertificateLedger.getVerification().getVerifierId());
            equalLCerts &= locationCertificateProver.getVerification().getClaimId().equals(locationCertificateLedger.getVerification().getClaimId());
            equalLCerts &= locationCertificateProver.getVerification().getEndorsementIdsList().equals(locationCertificateLedger.getVerification().getEndorsementIdsList());
            equalLCerts &= locationCertificateProver.getVerification().getTime().equals(locationCertificateLedger.getVerification().getTime());
            equalLCerts &= locationCertificateProver.getVerification().getEvidenceType().equals(locationCertificateLedger.getVerification().getEvidenceType());
            equalLCerts &= locationCertificateProver.getVerification().getEvidence().equals(locationCertificateLedger.getVerification().getEvidence());
            equalLCerts &= proverVerifierSignature.getValue().equals(ledgerVerifierSignature.getValue());
            equalLCerts &= proverVerifierSignature.getCryptoAlgo().equals(ledgerVerifierSignature.getCryptoAlgo());
            equalLCerts &= proverVerifierSignature.getNonce() == ledgerVerifierSignature.getNonce();

            boolean equalSignatures = locationCertificateProverSignature.getCryptoAlgo().equals(locationCertificateLedgerSignature.getCryptoAlgo()) && locationCertificateProverSignature.getValue().equals(locationCertificateLedgerSignature.getValue()) &&
                    locationCertificateProverSignature.getNonce() == locationCertificateLedgerSignature.getNonce();

            if(!(equalIDs && equalLCerts && equalSignatures)){
                System.out.println("equalIDS = " + equalIDs);
                System.out.println("equalLCerts = " + equalLCerts);
                System.out.println("equalSignatures = " + equalSignatures);
                throw new Exception("THE LEDGER IS REALLY LYING");
            }



            List<String> pathCalculated = PATH(leafIndex,locationProofsProto);


            if(auditPath.size() == pathCalculated.size()){
                for(int i = 0; i < pathCalculated.size(); i++){
                    if(!auditPath.get(i).equals(pathCalculated.get(i))){
                        throw new Exception("THE LEDGER IS LYING");
                    }
                }
            } else{
                throw new Exception("THE LEDGER IS LYING");
            }
            SLF4J.logger.info(String.valueOf(auditPath));
            SLF4J.logger.info(String.valueOf(pathCalculated));
            SLF4J.logger.info("ENTERED HERE, AUDIT PATHS ARE THE SAME");

            counter++;
            //PLACEHOLDER
            if(counter % 1 == 0){
                URL urlCheck = new URL("https://localhost:8446/api/v1/monitor/mth-check");

                HttpURLConnection connPostCheck = (HttpURLConnection) urlCheck.openConnection();

                connPostCheck.setRequestMethod("POST");
                connPostCheck.setRequestProperty("Content-Type", "application/x-protobuf");
                connPostCheck.setRequestProperty("Accept", "application/x-protobuf");
                connPostCheck.setDoOutput(true);
                connPostCheck.connect();


                OutputStream osCheck = connPostCheck.getOutputStream();
                osCheck.write(sth.toByteArray());
                osCheck.flush();
                osCheck.close();
                //int responseCode = connPost.getResponseCode();
                //InputStream is = connPost.getInputStream();

                SureThing.MTHCheck mthCheck = SureThing.MTHCheck.parseFrom(connPostCheck.getInputStream());
                System.out.println("The MTHCheck is " + mthCheck.getIsMTHEqual());
            }
            return auditResultLog;

            } catch (Exception e) {
                e.printStackTrace();
            }
        return null;
    }

    public SureThing.ConsistencyProofResultProto gossipSTH(SureThing.SignedTreeHeadProto STH) {
        SureThing.ConsistencyProofResultProto consistencyProofResult = SureThing.ConsistencyProofResultProto.newBuilder().build();
        try {
            if (this.getSTH().getMth().getTreeSize() <= STH.getMth().getTreeSize() || this.getSTH().getMth().getTimestamp() <= STH.getMth().getTimestamp()) {
                SLF4J.logger.info("entered here, going to ask for consistency proof");
                SLF4J.logger.info("STH1: " + this.STH);
                SLF4J.logger.info("STH2: " + STH);
                URL consistencyProofUrl = new URL("https://localhost:8443/api/v1/ledger/consistency-proof");

                HttpURLConnection connPost = (HttpURLConnection) consistencyProofUrl.openConnection();

                connPost.setRequestMethod("POST");
                connPost.setRequestProperty("Content-Type", "application/x-protobuf");
                connPost.setRequestProperty("Accept", "application/x-protobuf");
                connPost.setDoOutput(true);
                connPost.connect();

                SureThing.ConsistencyProofRequestProto consistencyProofRequest = SureThing.ConsistencyProofRequestProto.newBuilder()
                        .setSth1(this.STH)
                        .setSth2(STH).build();

                OutputStream os = connPost.getOutputStream();
                os.write(consistencyProofRequest.toByteArray());
                os.flush();
                os.close();
                //int responseCode = connPost.getResponseCode();
                //InputStream is = connPost.getInputStream();

                consistencyProofResult = SureThing.ConsistencyProofResultProto.parseFrom(connPost.getInputStream());
                SLF4J.logger.info("CONSISTENCY PROOF HASHES: " + consistencyProofResult.getConsistencyProofHashesList());
                if((this.getSTH().getMth().getTreeSize() == STH.getMth().getTreeSize() && consistencyProofResult.getConsistencyProofHashesList().size() == 0) || (this.getSTH().getMth().getTreeSize() < STH.getMth().getTreeSize() && consistencyProofResult.getConsistencyProofHashesList().size() > 0)) {
                    this.setSTH(STH);
                    System.out.println("NEW STH: " + this.getSTH());
                } else{
                    throw new Exception("THE LEDGER IS REAAAAAAAAAAALLY LYING");
                }
            }
        } catch(Exception e){
            e.printStackTrace();
        }
        return consistencyProofResult;
    }
}
