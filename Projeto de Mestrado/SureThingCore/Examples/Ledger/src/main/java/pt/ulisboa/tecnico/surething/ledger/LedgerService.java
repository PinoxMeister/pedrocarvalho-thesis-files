package pt.ulisboa.tecnico.surething.ledger;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ulisboa.tecnico.surething.ledger.proto.SureThingEntities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LedgerService {
    private final LocationProofRepository locationProofRepository;

    @Autowired
    public LedgerService(LocationProofRepository locationProofRepository) {
        this.locationProofRepository = locationProofRepository;
    }

    public void storeNewLP(SureThingEntities.LocationProofProto lp) {
        System.out.println(lp);
        LocationProof lpToStore = new LocationProof(lp.getGeolocation(), lp.getProverId(), lp.getVerifierId(), lp.getCa(), lp.getTimestamp(), lp.getEvidence());
        locationProofRepository.save(lpToStore);
    }

    public SureThingEntities.LocationProofProto getLocationProofs(long id){

        Optional<LocationProof> locationProof = locationProofRepository.findById(id);
        if(locationProof.isPresent()){
            return SureThingEntities.LocationProofProto.newBuilder()
                    .setGeolocation(locationProof.get().getGeolocation())
                    .setProverId(locationProof.get().getProverId())
                    .setVerifierId(locationProof.get().getVerifierId())
                    .setCa(locationProof.get().getCa())
                    .setTimestamp(locationProof.get().getTimestamp())
                    .setEvidence(locationProof.get().getEvidence())
                    .build();
        }
        else{
            return null;
        }
    }
}
