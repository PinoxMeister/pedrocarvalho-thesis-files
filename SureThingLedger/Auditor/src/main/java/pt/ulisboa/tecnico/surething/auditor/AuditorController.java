package pt.ulisboa.tecnico.surething.auditor;

import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/auditor")
public class AuditorController {
    private final AuditorService auditorService;

    @Autowired
    public AuditorController(AuditorService auditorService) {
        this.auditorService = auditorService;
    }

    @PostMapping
    public SureThing.AuditResultProto getAuditProof(@RequestBody SureThing.SLPTProto slpt){
        return auditorService.getAuditProof(slpt);
    }

    @RequestMapping(value = "/gossip", method = RequestMethod.POST)
    public SureThing.ConsistencyProofResultProto gossipSTH(@RequestBody SureThing.SignedTreeHeadProto STH){
        return auditorService.gossipSTH(STH);
    }
}
