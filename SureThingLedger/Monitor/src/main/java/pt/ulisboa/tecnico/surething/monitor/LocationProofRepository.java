package pt.ulisboa.tecnico.surething.monitor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationProofRepository extends JpaRepository<SignedLocationCertificate, Long> {

    //@Query("SELECT lp FROM Ledger lp WHERE lp.proverId = ?1")
    Optional<SignedLocationCertificate> findLocationProofById(Long Id);

}
