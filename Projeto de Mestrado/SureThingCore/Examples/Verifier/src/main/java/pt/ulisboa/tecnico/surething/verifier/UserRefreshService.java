package pt.ulisboa.tecnico.surething.verifier;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserRefreshService {
    private final UserRepository userRepository;

    @Autowired
    public UserRefreshService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public JSONObject refreshToken(Long id){
        Optional<UserSureThing> user = userRepository.findUserById(id);
        UserSureThing newUser;
        JSONObject userJson = new JSONObject();
        if(user.isPresent()) {
            newUser = user.get();
            String token = getJWTToken(newUser.getUsername());
            newUser.setToken(token);
            userJson.put("id", newUser.getId());
            userJson.put("username", newUser.getUsername());
            userJson.put("password", newUser.getPassword());
            userJson.put("token", newUser.getToken());
            userRepository.save(newUser);
        }
        return userJson;
    }

    private String getJWTToken(String username) {
        //secretKey = MacProvider.generateKey();
        //String secretKeyString = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        //String secretKey = "mySecretKey";
        List<GrantedAuthority> grantedAuthorities = AuthorityUtils
                .commaSeparatedStringToAuthorityList("ROLE_USER");

        String token = Jwts
                .builder()
                .setId("User")
                .setSubject(username)
                .claim("authorities",
                        grantedAuthorities.stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toList()))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 600000))
                .signWith(SignatureAlgorithm.HS512,
                        JWTAuthorizationFilter.SECRET.getBytes()).compact();

        return "Bearer " + token;
    }
}
