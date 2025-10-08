package pt.ulisboa.tecnico.surething.ledger;


import javax.persistence.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Entity
@Table
public class LocationProof {
    @Id
    @SequenceGenerator(name = "locationproof_sequence", sequenceName = "locationproof_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "locationproof_sequence")
    private Long id;
    private String geolocation;
    private Long proverId;
    private Long verifierId;
    private Long ca;
    private Long timestamp;
    private String evidence;

    public LocationProof(String geolocation, Long proverId, Long verifierId, Long ca, Long timestamp, String evidence) {
        this.geolocation = geolocation;
        this.proverId = proverId;
        this.verifierId = verifierId;
        this.ca = ca;
        this.timestamp = timestamp;
        this.evidence = evidence;
    }

    public LocationProof(Long id, String geolocation, Long proverId, Long verifierId, Long ca, Long timestamp, String evidence) {
        this.id = id;
        this.geolocation = geolocation;
        this.proverId = proverId;
        this.verifierId = verifierId;
        this.ca = ca;
        this.timestamp = timestamp;
        this.evidence = evidence;
    }

    public LocationProof() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGeolocation() {
        return geolocation;
    }

    public void setGeolocation(String geolocation) {
        this.geolocation = geolocation;
    }

    public Long getProverId() {
        return proverId;
    }

    public void setProverId(Long proverId) {
        this.proverId = proverId;
    }

    public Long getVerifierId() {
        return verifierId;
    }

    public void setVerifierId(Long verifierId) {
        this.verifierId = verifierId;
    }

    public Long getCa() {
        return ca;
    }

    public void setCa(Long ca) {
        this.ca = ca;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public String getEvidence() { return evidence; }

    public void setEvidence(String evidence) { this.evidence = evidence; }

    @Override
    public String toString() {
        return "LocationProof{" +
                "id=" + id +
                ", geolocation='" + geolocation + '\'' +
                ", proverId=" + proverId +
                ", verifierId=" + verifierId +
                ", ca=" + ca +
                ", timestamp=" + timestamp +
                ", evidence='" + evidence + '\'' +
                '}';
    }
}
