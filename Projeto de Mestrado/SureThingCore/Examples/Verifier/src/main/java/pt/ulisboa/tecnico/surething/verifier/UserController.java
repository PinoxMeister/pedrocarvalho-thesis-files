package pt.ulisboa.tecnico.surething.verifier;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.web.bind.annotation.*;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import pt.ulisboa.tecnico.surething.verifier.proto.SureThingEntities;

@RestController
@RequestMapping(path = "api/v1/user")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public SureThingEntities.UserSureThingProto login(@RequestBody SureThingEntities.UserSureThingProto userDetails) {
        return userService.login(userDetails);
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public SureThingEntities.UserSureThingProto register(@RequestBody SureThingEntities.UserSureThingProto userDetails) {
        return userService.register(userDetails);
    }
}
