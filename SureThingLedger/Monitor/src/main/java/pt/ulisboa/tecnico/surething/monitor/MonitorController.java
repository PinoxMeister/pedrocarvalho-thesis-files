package pt.ulisboa.tecnico.surething.monitor;

import eu.surething_project.core.SureThing;
import eu.surething_project.core.Time;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(path = "api/v1/monitor")
public class MonitorController {
    private final MonitorService monitorService;

    @Autowired
    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @RequestMapping(value = "/verifierId", method = RequestMethod.GET)
    public SureThing.LocationCertificatesProto getLocationProofsByVerifierId(@RequestParam String verifierId){
        return monitorService.getLocationProofsByVerifierId(verifierId);
    }

    @RequestMapping(value = "/evidenceType", method = RequestMethod.GET)
    public SureThing.LocationCertificatesProto getLocationProofsByEvidenceType(@RequestParam String evidenceType){
        return monitorService.getLocationProofsByEvidenceType(evidenceType);
    }

    @RequestMapping(value = "/time", method = RequestMethod.POST)
    public SureThing.LocationCertificatesProto getLocationProofsByTime(@RequestBody Time time){
        return monitorService.getLocationProofsByTime(time);
    }

    @RequestMapping(value = "/mth-check", method = RequestMethod.POST)
    public SureThing.MTHCheck getMTHStatus(@RequestBody SureThing.SignedTreeHeadProto STH){
        return monitorService.getMTHStatus(STH);
    }
}
