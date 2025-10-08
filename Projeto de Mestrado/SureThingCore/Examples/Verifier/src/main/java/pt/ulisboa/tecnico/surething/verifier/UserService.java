package pt.ulisboa.tecnico.surething.verifier;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.crypto.MacProvider;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import pt.ulisboa.tecnico.surething.verifier.proto.SureThingEntities;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private Key secretKey;
    private final int salt = 10; //salt

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SureThingEntities.UserSureThingProto register(SureThingEntities.UserSureThingProto user){
        Optional<UserSureThing> userDB = userRepository.findUserSureThingByUsername(user.getUsername());
        if(userDB.isPresent()){//user with that username already exists
            return SureThingEntities.UserSureThingProto.newBuilder()
                    .setPassword("")
                    .setUsername("")
                    .setToken("")
                    .setId(0)
                    .build();
        }
        else{ //can create a new account
            String token = getJWTToken(user.getUsername());
            UserSureThing domain_user = new UserSureThing(user.getId(), user.getUsername(),
                    hash(user.getPassword()), token);
            //user.setToken(token);
            userRepository.save(domain_user);
            return SureThingEntities.UserSureThingProto.newBuilder()
                    .setId(domain_user.getId())
                    .setUsername(user.getUsername())
                    .setPassword(user.getPassword())
                    .setToken(token)
                    .build();
        }
    }

    public SureThingEntities.UserSureThingProto login(SureThingEntities.UserSureThingProto user){
        //first find if there is a user with that username
        Optional<UserSureThing> userSureThing = userRepository.findUserSureThingByUsername(user.getUsername());
        System.out.println(userSureThing.get());
        System.out.println(BCrypt.checkpw(user.getPassword(), userSureThing.get().getPassword()));
        if(userSureThing.isPresent()) { //we need to check the password
            if (BCrypt.checkpw(user.getPassword(), userSureThing.get().getPassword())) {
                //same password
                System.out.println("User " + user.getUsername() + "logged in!");
                String token = getJWTToken(user.getUsername());
                SureThingEntities.UserSureThingProto new_user;
                if (userSureThing.get().getToken() == null) {
                    userSureThing.get().setToken(token);
                    userRepository.save(userSureThing.get());
                    new_user = SureThingEntities.UserSureThingProto.newBuilder(user)
                            .setToken(token)
                            .build();
                    return new_user;
                } else {
                    new_user = SureThingEntities.UserSureThingProto.newBuilder(user)
                            .setToken(userSureThing.get().getToken())
                            .build();
                    return new_user;
                }

            }
        }// username does not exist or password incorrect
        return SureThingEntities.UserSureThingProto.newBuilder()
                .setPassword("")
                .setUsername("")
                .setToken("")
                .setId(0)
                .build();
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

    public String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(salt));
    }

    public boolean verifyHash(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }



}
