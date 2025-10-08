package pt.ulisboa.tecnico.surething.ledger;

import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import eu.surething_project.core.*;
import eu.surething_project.core.LocationCertificate;
import eu.surething_project.core.Signature;
import eu.surething_project.signature.util.SignatureManager;
import org.bouncycastle.util.encoders.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.lang.reflect.Array;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.cert.Certificate;
import java.sql.SQLOutput;
import java.util.*;

@Service
public class LedgerService {
    private Certificate cert = null;
    private PublicKey publicKey = null;
    private KeyPair kp = null;
    private PrivateKey privateKey = null;
    private final LocationProofRepository locationProofRepository;
    private List<SureThing.SignedLocationCertificateProto> locationProofs = new ArrayList<>();
    private int lastLPIndexSaved = 0;
    private Map<SureThing.SignedLocationCertificateProto, SureThing.SignedTreeHeadProto> signedTreeHeads = new HashMap<>();
    private SureThing.SignedTreeHeadProto STH = SureThing.SignedTreeHeadProto.newBuilder().build();

    @Value("${ledger.id}")
    private int ledgerId;

    @Autowired
    public LedgerService(LocationProofRepository locationProofRepository) {
        this.locationProofRepository = locationProofRepository;
    }

    public String MTHCaller(List<SureThing.SignedLocationCertificateProto> entries){
        StringBuilder list = new StringBuilder();
        for(SureThing.SignedLocationCertificateProto lcert: entries){
            SLF4J.logger.info(String.valueOf(lcert));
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

    public List<String> PROOF(int numberOfKnownElements, List<SureThing.SignedLocationCertificateProto> newTree){
        return SUBPROOF(numberOfKnownElements, newTree, true);
    }

    public List<String> SUBPROOF(int numberOfKnownElements, List<SureThing.SignedLocationCertificateProto> newTree, boolean bool){
        List<String> returnList = new ArrayList<>();
        if(numberOfKnownElements == newTree.size() && bool == true){
            return returnList;
        } else if(numberOfKnownElements == newTree.size() && bool == false){
            returnList.add(MTHCaller(newTree));
            return returnList;
        } else{
            List<String> temporaryList = new ArrayList<>();
            int k = 1;
            while(k < newTree.size()){
                k = 2*k;
            }
            k = k/2;
            if(numberOfKnownElements <= k){
                temporaryList.add(MTHCaller(newTree.subList(k, newTree.size())));
                returnList.addAll(SUBPROOF(numberOfKnownElements, newTree.subList(0, k), bool));
                returnList.addAll(temporaryList);
            } else{
                temporaryList.add(MTHCaller(newTree.subList(0, k)));
                returnList.addAll(SUBPROOF(numberOfKnownElements - k, newTree.subList(k, newTree.size()), false));
                returnList.addAll(temporaryList);
            }
        }
        return returnList;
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

    public SureThing.SLPTProto storeNewLP(LocationCertificate locationCertificate) {

        byte[] signedLCertArray = signLocationCertificate(locationCertificate);
        Random randomLCert = new Random();
        Signature LCertSignature = Signature.newBuilder()
                .setCryptoAlgo("SHA256withRSA")
                .setValue(ByteString.copyFrom(signedLCertArray))
                .setNonce(randomLCert.nextLong()).build();

        SureThing.SignedLocationCertificateProto signedLocationCertificate = SureThing.SignedLocationCertificateProto.newBuilder()
                .setLocationCertificate(locationCertificate)
                .setSignature(LCertSignature).build();

        this.locationProofs.add(signedLocationCertificate);
        SLF4J.logger.info("THIS.LOCATIONPROOFS");
        SLF4J.logger.info(String.valueOf(this.locationProofs));

        SureThing.MerkleTreeHeadProto MTH = SureThing.MerkleTreeHeadProto.newBuilder()
                .setTimestamp(System.currentTimeMillis())
                .setTreeSize(this.locationProofs.size())
                .setMerkleTreeRoot(MTHCaller(this.locationProofs)).build();

        byte[] sth = signMTH(MTH);
        Random random = new Random();
        Signature sthSignature = Signature.newBuilder()
                .setCryptoAlgo("SHA256withRSA")
                .setValue(ByteString.copyFrom(sth))
                .setNonce(random.nextLong()).build();

        this.STH = SureThing.SignedTreeHeadProto.newBuilder()
                .setMth(MTH)
                .setSignature(sthSignature).build();

        this.signedTreeHeads.put(signedLocationCertificate, this.STH);

        SureThing.SLPTProto SLPT = SureThing.SLPTProto.newBuilder()
                .setLogId(ledgerId)
                .setTimestamp(System.currentTimeMillis())
                .setSignedLocationCertificate(signedLocationCertificate).build();

        SLF4J.logger.info("SIGNED TREE HEAD");
        SLF4J.logger.info(String.valueOf(this.signedTreeHeads.get(signedLocationCertificate)));

        return SLPT;
    }

    public byte[] signMTH(SureThing.MerkleTreeHeadProto MTH){
        byte[] STH = null;
        try {
            if(cert == null && publicKey == null && kp == null && privateKey == null) {
                FileInputStream is = new FileInputStream("src/main/resources/ledger.p12");

                KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
                keystore.load(is, "ledger".toCharArray());

                String alias = "ledgerCert";

                Key key = keystore.getKey(alias, "ledger".toCharArray());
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
            STH = SignatureManager.sign(MTH.toByteArray(), privateKey);
        } catch(Exception e){
            e.printStackTrace();
        }
        return STH;
    }

    public byte[] signLocationCertificate(LocationCertificate locationCertificate){
        byte[] SLC = null;
        try {
            if(cert == null && publicKey == null && kp == null && privateKey == null) {
                FileInputStream is = new FileInputStream("src/main/resources/ledger.p12");

                KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
                keystore.load(is, "ledger".toCharArray());

                String alias = "ledgerCert";

                Key key = keystore.getKey(alias, "ledger".toCharArray());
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
        } catch(Exception e){
            e.printStackTrace();
        }
        return SLC;
    }


    public SureThing.LogContentsProto getLocationProofs(){
        SureThing.LogContentsProto logContents = SureThing.LogContentsProto.newBuilder().build();

        try{
            List<SignedLocationCertificate> signedLocationCertificates = locationProofRepository.findAll();
            SureThing.LocationCertificatesProto.Builder locationCertificatesProtoBuilder = SureThing.LocationCertificatesProto.newBuilder();
            for(SignedLocationCertificate signedLp: signedLocationCertificates){
                LocationVerification locationVerification = LocationVerification.newBuilder()
                        .setVerifierId(signedLp.getLocationCertificate().getVerifierId())
                        .setClaimId(signedLp.getLocationCertificate().getClaimId())
                        .addAllEndorsementIds(signedLp.getLocationCertificate().getEndorsementIds())
                        .setTime(Time.parseFrom(signedLp.getLocationCertificate().getTime()))
                        .setEvidenceType(signedLp.getLocationCertificate().getEvidenceType())
                        .setEvidence(Any.parseFrom(signedLp.getLocationCertificate().getEvidence())).build();

                LocationCertificate locationCertificate = LocationCertificate.newBuilder()
                        .setVerification(locationVerification)
                        .setVerifierSignature(Signature.parseFrom(signedLp.getLocationCertificate().getVerifierSignature())).build();

                byte[] signatureArray = signLocationCertificate(locationCertificate);
                Random random = new Random();
                Signature signature = Signature.newBuilder()
                        .setCryptoAlgo("SHA256withRSA")
                        .setValue(ByteString.copyFrom(signatureArray))
                        .setNonce(random.nextLong()).build();

                SureThing.SignedLocationCertificateProto lCertConverted = SureThing.SignedLocationCertificateProto.newBuilder()
                        .setId(signedLp.getId())
                        .setLocationCertificate(locationCertificate)
                        .setSignature(signature).build();

                locationCertificatesProtoBuilder.addSignedLocationCertificate(lCertConverted);
            }

            SureThing.LocationCertificatesProto locationCertificatesProto = locationCertificatesProtoBuilder.build();


            logContents = SureThing.LogContentsProto.newBuilder()
                    .setId(this.ledgerId)
                    .setSignedLocationCertificates(locationCertificatesProto)
                    .setSTH(this.STH).build();

        } catch(Exception e){
            e.printStackTrace();
        }

        return logContents;

    }

    public SureThing.AuditResultProto auditProof(Long treeSize, String lpHash) {
        List<SureThing.SignedLocationCertificateProto> signedLps = new ArrayList<>();
        Long leafIndex = Long.valueOf(-1);
        List<String> auditPath = new ArrayList<>();

        //TODO:REMOVE MALICIOUSLY THE LAST ELEMENT OF THE TREE TO TEST IF THE INFRASTRUCTURE DETECTS THIS
        this.signedTreeHeads.remove(this.locationProofs.get(this.locationProofs.size() - 1));
        this.locationProofs.remove(this.locationProofs.size() - 1);
        //signedLps.remove(signedLps.size() - 1);

        System.out.println("O TREESIZE RECEBIDO ERA " + treeSize);
        if(treeSize > this.locationProofs.size()){
            treeSize = Long.valueOf(this.locationProofs.size());
            System.out.println("MODIFIQUEI O TREESIZE PARA " + treeSize);
        }
        for(int i = 0; i < treeSize; i++){
            signedLps.add(this.locationProofs.get(i));
        }


        SureThing.SignedLocationCertificateProto lastLP = signedLps.get(signedLps.size() - 1);
        SureThing.SignedTreeHeadProto lastSTH = this.signedTreeHeads.get(lastLP);

        try {
            for (int i = 0; i < signedLps.size(); i++) {
                String hash = toHexString(getSHA(signedLps.get(i).getLocationCertificate().toString()));
                if(lpHash.equals(hash)){
                    leafIndex = Long.valueOf(i);
                    auditPath = PATH(leafIndex, signedLps);
                }
            }


            SureThing.LocationCertificatesProto locationCertificatesProto = SureThing.LocationCertificatesProto.newBuilder()
                    .addAllSignedLocationCertificate(signedLps).build();

            SureThing.AuditResultProto auditResult = SureThing.AuditResultProto.newBuilder()
                    .setSignedLocationCertificates(locationCertificatesProto)
                    .setLeafIndex(leafIndex)
                    .addAllAuditPath(auditPath)
                    .setSTH(lastSTH).build();


            return auditResult;

        } catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    public SureThing.ConsistencyProofResultProto getConsistencyProof(SureThing.ConsistencyProofRequestProto consistencyProofRequest) throws Exception {
        List<SureThing.SignedLocationCertificateProto> signedLps = new ArrayList<>();
        List<String> consistencyProofNodes = new ArrayList<>();
        SureThing.SignedTreeHeadProto sth1 = consistencyProofRequest.getSth1();
        SureThing.SignedTreeHeadProto sth2 = consistencyProofRequest.getSth2();

        Long treeSize1 = sth1.getMth().getTreeSize();
        Long treeSize2 = sth2.getMth().getTreeSize();

        if(treeSize1 > this.locationProofs.size() || treeSize2 > this.locationProofs.size()){
            //The ledger is lying
            SureThing.ConsistencyProofResultProto consistencyProofResult = null;
            return consistencyProofResult;
        }

        if(treeSize1 < treeSize2){
            for(int i = 0; i < treeSize2; i++){
                signedLps.add(this.locationProofs.get(i));
            }
            consistencyProofNodes = PROOF(treeSize1.intValue(),signedLps);
        } else{
            for(int i = 0; i < treeSize1; i++){
                signedLps.add(this.locationProofs.get(i));
            }
            consistencyProofNodes = PROOF(treeSize2.intValue(),signedLps);
        }

        SureThing.SignedLocationCertificateProto lastLP = signedLps.get(signedLps.size() - 1);
        SureThing.SignedTreeHeadProto STH = this.signedTreeHeads.get(lastLP);

        SureThing.ConsistencyProofResultProto consistencyProofResult = SureThing.ConsistencyProofResultProto.newBuilder()
                .setSTH(STH)
                .addAllConsistencyProofHashes(consistencyProofNodes)
                .addAllMerkleTreeElements(signedLps).build();

        System.out.println("CONSISTENCY PROOF RESULT" + consistencyProofResult);
        return consistencyProofResult;
    }

    public void storeNewLPS() {
        SureThing.MerkleTreeHeadProto MTH = SureThing.MerkleTreeHeadProto.newBuilder()
                .setTimestamp(System.currentTimeMillis())
                .setTreeSize(this.locationProofs.size())
                .setMerkleTreeRoot(MTHCaller(this.locationProofs)).build();

        byte[] sth = signMTH(MTH);
        Random random = new Random();
        Signature signature = Signature.newBuilder()
                .setCryptoAlgo("SHA256withRSA")
                .setValue(ByteString.copyFrom(sth))
                .setNonce(random.nextLong()).build();

        this.STH = SureThing.SignedTreeHeadProto.newBuilder()
                .setMth(MTH)
                .setSignature(signature).build();

        SLF4J.logger.info("STH WHEN STORING");
        SLF4J.logger.info(String.valueOf(this.STH));

        for(int i = this.lastLPIndexSaved; i < this.locationProofs.size(); i++) {
            SureThing.SignedLocationCertificateProto signedLp = this.locationProofs.get(i);
            SLF4J.logger.info("SIGNED LP WHEN STORING");
            SLF4J.logger.info(String.valueOf(signedLp));

            pt.ulisboa.tecnico.surething.ledger.LocationCertificate lpToStore = new pt.ulisboa.tecnico.surething.ledger.LocationCertificate(signedLp.getLocationCertificate().getVerification().getVerifierId(),
                    signedLp.getLocationCertificate().getVerification().getClaimId(), signedLp.getLocationCertificate().getVerification().getEndorsementIdsList(),
                    signedLp.getLocationCertificate().getVerification().getTime().toByteArray(), signedLp.getLocationCertificate().getVerification().getEvidenceType(),
                    signedLp.getLocationCertificate().getVerification().getEvidence().toByteArray(), signedLp.getLocationCertificate().getVerifierSignature().toByteArray());

            SLF4J.logger.info("LOCATION CERTIFICATE TO STORE");
            SLF4J.logger.info(String.valueOf(lpToStore));

            Signature lpToStoreSignature = signedLp.getSignature();
            SignedLocationCertificate signedLocationCertificate = new SignedLocationCertificate(lpToStore, lpToStoreSignature.toByteArray());
            SLF4J.logger.info("SIGNED LOCATION CERTIFICATE TO STORE");
            SLF4J.logger.info(String.valueOf(signedLocationCertificate));
            locationProofRepository.save(signedLocationCertificate);
        }
        this.lastLPIndexSaved = this.locationProofs.size();
    }

    public SureThing.CertificateProto getCertificate() {
        SureThing.CertificateProto certificateProto = null;
        try {
            Path path = Paths.get(".\\src\\main\\resources\\ledger.crt");
            byte[] data = Files.readAllBytes(path);
            certificateProto = SureThing.CertificateProto.newBuilder()
                    .setCertificate(ByteString.copyFrom(data)).build();
            SLF4J.logger.info("CERTIFICATE DATA: " + certificateProto);
        } catch(Exception e){
            e.printStackTrace();
        }
        return certificateProto;
    }
}
