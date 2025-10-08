package pt.ulisboa.tecnico.surething.ledger;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.surething.ledger.proto.SureThingEntities;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "api/v1/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    @Autowired
    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public SureThingEntities.LocationProofProto getLocationProofs(@RequestParam long id){
        return ledgerService.getLocationProofs(id);
    }

    @PostMapping
    public void storeNewLP(@RequestBody SureThingEntities.LocationProofProto lp){
        ledgerService.storeNewLP(lp);
    }
}
