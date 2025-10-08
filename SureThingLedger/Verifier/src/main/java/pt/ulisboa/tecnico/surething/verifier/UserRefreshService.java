package pt.ulisboa.tecnico.surething.verifier;

import eu.surething_project.core.SureThing;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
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

    public SureThing.UserSureThingProto refreshToken(Long id){
        Optional<UserSureThing> user = userRepository.findUserById(id);
        SureThing.UserSureThingProto.Builder newUserBuilder = SureThing.UserSureThingProto.newBuilder();
        SureThing.UserSureThingProto userProto = null;
        if(user.isPresent()) {
            UserSureThing newUser = user.get();
            String token = getJWTToken(newUser.getUsername());
            userProto = newUserBuilder
                    .setId(newUser.getId())
                    .setUsername(newUser.getUsername())
                    .setPassword(newUser.getPassword())
                    .setToken(token).build();
            newUser.setToken(token);
            userRepository.save(newUser);
        }
        return userProto;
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
                .setExpiration(new Date(System.currentTimeMillis() + 600000000))
                .signWith(SignatureAlgorithm.HS512,
                        JWTAuthorizationFilter.SECRET.getBytes()).compact();

        return "Bearer " + token;
    }
}
