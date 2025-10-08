package pt.ulisboa.tecnico.surething.ledger;

import eu.surething_project.core.Signature;

import javax.persistence.*;
import java.util.Arrays;

@Entity
@Table
public class SignedLocationCertificate {
    @Id
    @SequenceGenerator(name = "locationcertificate_sequence", sequenceName = "locationcertificate_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "locationcertificate_sequence")
    private Long id;

    @Embedded
    private LocationCertificate locationCertificate;

    private byte[] ledgerSignature;


    public SignedLocationCertificate(Long id, LocationCertificate locationCertificate, byte[] ledgerSignature) {
        this.id = id;
        this.locationCertificate = locationCertificate;
        this.ledgerSignature = ledgerSignature;
    }

    public SignedLocationCertificate(LocationCertificate locationCertificate, byte[] ledgerSignature) {
        this.locationCertificate = locationCertificate;
        this.ledgerSignature = ledgerSignature;
    }

    public SignedLocationCertificate() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocationCertificate getLocationCertificate() {
        return locationCertificate;
    }

    public void setLocationCertificate(LocationCertificate locationCertificate) {
        this.locationCertificate = locationCertificate;
    }

    public byte[] getLedgerSignature() {
        return ledgerSignature;
    }

    public void setLedgerSignature(byte[] ledgerSignature) {
        this.ledgerSignature = ledgerSignature;
    }

    @Override
    public String toString() {
        return "SignedLocationCertificate{" +
                "id=" + id +
                ", locationCertificate=" + locationCertificate +
                ", ledgerSignature=" + Arrays.toString(ledgerSignature) +
                '}';
    }
}
