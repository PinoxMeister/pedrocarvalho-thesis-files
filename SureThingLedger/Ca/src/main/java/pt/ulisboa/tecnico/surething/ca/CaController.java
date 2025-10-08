package pt.ulisboa.tecnico.surething.ca;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import eu.surething_project.core.SureThing;

@RestController
@RequestMapping(path = "api/v1/ca")
public class CaController {

    private final CaService caService;

    @Autowired
    public CaController(CaService caService) {
        this.caService = caService;
    }

    @PostMapping
    public SureThing.CertificateProto generateCertificate(@RequestBody SureThing.CertificateSigningRequestProto csr){
        return caService.generateCertificate(csr);
    }
}
