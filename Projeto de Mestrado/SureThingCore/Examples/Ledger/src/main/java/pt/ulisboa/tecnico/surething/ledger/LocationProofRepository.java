package pt.ulisboa.tecnico.surething.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationProofRepository extends JpaRepository<LocationProof, Long> {

    //@Query("SELECT lp FROM Ledger lp WHERE lp.proverId = ?1")
    Optional<LocationProof> findLocationProofsByProverId(Long proverId);

}
