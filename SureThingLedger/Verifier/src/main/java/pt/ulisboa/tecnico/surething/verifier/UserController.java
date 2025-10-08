package pt.ulisboa.tecnico.surething.verifier;

import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/user")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public SureThing.UserSureThingProto login(@RequestBody SureThing.UserSureThingProto userDetails) {
        return userService.login(userDetails);
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public SureThing.UserSureThingProto register(@RequestBody SureThing.UserSureThingProto userDetails) {
        return userService.register(userDetails);
    }
}
