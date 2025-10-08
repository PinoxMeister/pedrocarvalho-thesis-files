package pt.ulisboa.tecnico.surething.ledger;

import com.google.protobuf.Any;
import com.google.protobuf.ProtocolStringList;
import eu.surething_project.core.Signature;
import eu.surething_project.core.Time;

import javax.persistence.ElementCollection;
import javax.persistence.Embeddable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Embeddable
public class LocationCertificate {
    private String verifierId;
    private String claimId;

    @ElementCollection
    private List<String> endorsementIds;

    private byte[] time;
    private String evidenceType;
    private byte[] evidence;
    private byte[] verifierSignature;


    public LocationCertificate(String verifierId, String claimId, List<String> endorsementIds, byte[] time, String evidenceType, byte[] evidence, byte[] verifierSignature) {
        this.verifierId = verifierId;
        this.claimId = claimId;
        this.endorsementIds = new ArrayList<>(endorsementIds);
        this.time = time;
        this.evidenceType = evidenceType;
        this.evidence = evidence;
        this.verifierSignature = verifierSignature;
    }

    public LocationCertificate() {

    }

    public LocationCertificate(String verifierId, String claimId, ProtocolStringList endorsementIds, byte[] time, String evidenceType,byte[] evidence, byte[] verifierSignature) {
        this.verifierId = verifierId;
        this.claimId = claimId;
        this.endorsementIds = new ArrayList<>(endorsementIds);
        this.time = time;
        this.evidenceType = evidenceType;
        this.evidence = evidence;
        this.verifierSignature = verifierSignature;
    }

    public String getVerifierId() {
        return verifierId;
    }

    public void setVerifierId(String verifierId) {
        this.verifierId = verifierId;
    }

    public String getClaimId() {
        return claimId;
    }

    public void setClaimId(String claimId) {
        this.claimId = claimId;
    }

    public List<String> getEndorsementIds() {
        return endorsementIds;
    }

    public void setEndorsementIds(List<String> endorsementIds) {
        this.endorsementIds = endorsementIds;
    }

    public byte[] getTime() {
        return time;
    }

    public void setTime(byte[] time) {
        this.time = time;
    }

    public String getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(String evidenceType) {
        this.evidenceType = evidenceType;
    }

    public byte[] getEvidence() {
        return evidence;
    }

    public void setEvidence(byte[] evidence) {
        this.evidence = evidence;
    }

    public byte[] getVerifierSignature() {
        return verifierSignature;
    }

    public void setVerifierSignature(byte[] verifierSignature) {
        this.verifierSignature = verifierSignature;
    }

    @Override
    public String toString() {
        return "LocationCertificate{" +
                "verifierId='" + verifierId + '\'' +
                ", claimId='" + claimId + '\'' +
                ", endorsementIds=" + endorsementIds +
                ", time=" + Arrays.toString(time) +
                ", evidenceType='" + evidenceType + '\'' +
                ", evidence=" + Arrays.toString(evidence) +
                ", verifierSignature=" + Arrays.toString(verifierSignature) +
                '}';
    }
}
