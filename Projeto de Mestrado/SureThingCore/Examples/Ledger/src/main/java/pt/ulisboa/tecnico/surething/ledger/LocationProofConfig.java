package pt.ulisboa.tecnico.surething.ledger;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class LocationProofConfig {

    @Bean
    CommandLineRunner commandLineRunner(LocationProofRepository repository){
        return args -> {
            LocationProof lp1 = new LocationProof("location A", Long.valueOf(1), Long.valueOf(1), Long.valueOf(1), System.currentTimeMillis(), "evidence1");
            LocationProof lp2 = new LocationProof("location B", Long.valueOf(2), Long.valueOf(3), Long.valueOf(4), System.currentTimeMillis(), "evidence2");

            repository.saveAll(List.of(lp1, lp2));
        };
    }
}
