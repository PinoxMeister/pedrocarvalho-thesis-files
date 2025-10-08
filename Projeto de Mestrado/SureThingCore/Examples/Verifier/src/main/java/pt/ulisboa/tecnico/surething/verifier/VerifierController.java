package pt.ulisboa.tecnico.surething.verifier;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.surething.verifier.proto.SureThingEntities;

@RestController
@RequestMapping(path = "api/v1/verifier")
public class VerifierController {
    private final VerifierService verifierService;

    @Autowired
    public VerifierController(VerifierService verifierService) {
        this.verifierService = verifierService;
    }


    @PostMapping
    public void storeNewLP(@RequestBody SureThingEntities.LocationProofProto lp){
        verifierService.storeNewLP(lp);
    }

}
