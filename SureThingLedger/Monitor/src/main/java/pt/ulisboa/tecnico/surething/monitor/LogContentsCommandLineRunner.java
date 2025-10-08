package pt.ulisboa.tecnico.surething.monitor;

import com.google.protobuf.ByteString;
import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.stereotype.Component;
import pt.ulisboa.tecnico.surething.MonitorApplication;


import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Timer;
import java.util.TimerTask;

@Component
public class LogContentsCommandLineRunner implements CommandLineRunner {

    @Autowired
    private MonitorService monitorService;

    private SureThing.LogContentsProto logContents;

    @Value("${ledger.mmd}")
    private int ledgerMMD;

    public void askLogContentsAndGossip(){
        try {
            URL url = new URL("https://localhost:8443/api/v1/ledger");
            HttpURLConnection connGet = (HttpURLConnection) url.openConnection();
            connGet.setRequestMethod("GET");
            connGet.setRequestProperty("Accept", "application/x-protobuf");
            int responseCode = connGet.getResponseCode();
            InputStream is = connGet.getInputStream();
            this.logContents = SureThing.LogContentsProto.parseFrom(is);
            SLF4J.logger.info(String.valueOf(logContents));
            monitorService.storeLocationProofs(logContents);

            URL auditorUrl = new URL("https://localhost:8445/api/v1/auditor/gossip");

            HttpURLConnection connPost = (HttpURLConnection) auditorUrl.openConnection();

            connPost.setRequestMethod("POST");
            connPost.setRequestProperty("Content-Type", "application/x-protobuf");
            connPost.setRequestProperty("Accept", "application/x-protobuf");
            connPost.setDoOutput(true);
            connPost.connect();

            SureThing.SignedTreeHeadProto STH = this.logContents.getSTH();


            OutputStream os = connPost.getOutputStream();
            os.write(STH.toByteArray());
            os.flush();
            os.close();
            //int responseCode = connPost.getResponseCode();
            //InputStream is = connPost.getInputStream();

            SureThing.ConsistencyProofResultProto consistencyProofResult = SureThing.ConsistencyProofResultProto.parseFrom(connPost.getInputStream());
            if (monitorService.getSTH().getMth().getTreeSize() <= consistencyProofResult.getSTH().getMth().getTreeSize() && monitorService.getSTH().getMth().getTimestamp() <= consistencyProofResult.getSTH().getMth().getTimestamp()) {
                SLF4J.logger.info("entered here, swapped STH's");
                monitorService.setSTH(consistencyProofResult.getSTH());
                SLF4J.logger.info(String.valueOf(monitorService.getSTH()));
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void run(String...args) {
        try {

            class DownloadLogContentsAndGossip extends TimerTask {
                public void run() {
                    SLF4J.logger.info("I AM DOWNLOADING LOG'S CONTENTS AND GOSSIPING");
                    askLogContentsAndGossip();
                }
            }

            // And From your main() method or any other method
            Timer timer = new Timer();
            timer.schedule(new DownloadLogContentsAndGossip(), 2*ledgerMMD, ledgerMMD);

        } catch (Exception e){
            e.printStackTrace();
        }
    }
}
