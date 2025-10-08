package pt.ulisboa.tecnico.surething.ledger;

import com.google.protobuf.ByteString;
import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Timer;
import java.util.TimerTask;

@Component
public class LedgerCommandLineRunner implements CommandLineRunner {

    @Autowired
    private LedgerService ledgerService;

    private SureThing.LogContentsProto logContents;

    @Value("${ledger.mmd}")
    private int ledgerMMD;


    @Override
    public void run(String...args) {
        try {

            class StoreNewLPS extends TimerTask {
                public void run() {
                    SLF4J.logger.info("I AM ADDING THE NEW EXISTENT LP'S AND RENEWING THE STH");
                    ledgerService.storeNewLPS();
                }
            }

            // And From your main() method or any other method
            Timer timerStoreNewLPS = new Timer();
            timerStoreNewLPS.schedule(new StoreNewLPS(), ledgerMMD, ledgerMMD);

        } catch (Exception e){
            e.printStackTrace();
        }
    }
}
