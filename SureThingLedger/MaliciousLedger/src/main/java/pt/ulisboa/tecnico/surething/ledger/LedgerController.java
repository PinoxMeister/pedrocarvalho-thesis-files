package pt.ulisboa.tecnico.surething.ledger;

import eu.surething_project.core.LocationCertificate;
import eu.surething_project.core.SignedLocationClaim;
import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    @Autowired
    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping
    public SureThing.SLPTProto storeNewLP(@RequestBody LocationCertificate locationCertificate){
        return ledgerService.storeNewLP(locationCertificate);
    }

    @GetMapping
    public SureThing.LogContentsProto getLocationProofs() {
        return ledgerService.getLocationProofs();
    }

    @RequestMapping(value = "/audit-proof", method = RequestMethod.POST)
    public SureThing.AuditResultProto getAuditProof(@RequestBody SureThing.AuditRequestProto auditRequest){
        Long treeSize = auditRequest.getTreeSize();
        SureThing.SLPTProto slpt = auditRequest.getSlpt();
        SureThing.SignedLocationCertificateProto signedLCert = slpt.getSignedLocationCertificate();
        try {
            String lpHash = ledgerService.toHexString(ledgerService.getSHA(signedLCert.getLocationCertificate().toString()));
            return ledgerService.auditProof(treeSize, lpHash);
        } catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @RequestMapping(value = "/consistency-proof", method = RequestMethod.POST)
    public SureThing.ConsistencyProofResultProto getConsistencyProof(@RequestBody SureThing.ConsistencyProofRequestProto consistencyProofRequest) throws Exception {
        return ledgerService.getConsistencyProof(consistencyProofRequest);
    }

    @RequestMapping(value = "/certificate", method = RequestMethod.GET)
    public SureThing.CertificateProto getCertificate(){
        return ledgerService.getCertificate();
    }
}
