package pt.ulisboa.tecnico.surething.verifier;

import eu.surething_project.core.SignedLocationClaim;
import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/verifier")
public class VerifierController {
    private final VerifierService verifierService;

    @Autowired
    public VerifierController(VerifierService verifierService) {
        this.verifierService = verifierService;
    }


    @PostMapping
    public SureThing.SLPTProto storeNewLP(@RequestBody SignedLocationClaim signedLClaim){
        return verifierService.storeNewLP(signedLClaim);
    }

}
