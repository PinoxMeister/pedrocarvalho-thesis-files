package pt.ulisboa.tecnico.surething.verifier;

import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/refresh")
public class UserRefreshController {
    private final UserRefreshService userRefreshService;

    @Autowired
    public UserRefreshController(UserRefreshService userRefreshService) {
        this.userRefreshService = userRefreshService;
    }

    @GetMapping
    public SureThing.UserSureThingProto refreshToken(@RequestParam Long id) {
        return userRefreshService.refreshToken(id);
    }
}
