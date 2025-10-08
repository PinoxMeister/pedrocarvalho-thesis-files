package pt.ulisboa.tecnico.surething.verifier;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserSureThing, Long> {
    Optional<UserSureThing> findUserById(Long userId);
    Optional<UserSureThing> findUserSureThingByUsername(String username);
}
