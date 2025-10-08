package pt.ulisboa.tecnico.surething.auditor;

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
import java.nio.file.StandardCopyOption;
import java.util.Timer;
import java.util.TimerTask;

@Component
public class AuditorCommandLineRunner implements CommandLineRunner {

    @Override
    public void run(String...args) {
        try {
            URL ledgerCertificateUrl = new URL("https://localhost:8443/api/v1/ledger/certificate");
            HttpURLConnection connGet = (HttpURLConnection) ledgerCertificateUrl.openConnection();
            connGet.setRequestMethod("GET");
            connGet.setRequestProperty("Accept", "application/x-protobuf");
            int responseCode = connGet.getResponseCode();
            InputStream is = connGet.getInputStream();
            SureThing.CertificateProto certificateProto = SureThing.CertificateProto.parseFrom(is);
            byte[] certificateBytes = certificateProto.getCertificate().toByteArray();

            Path path = Paths.get(".\\src\\main\\resources\\ledger.crt");
            Files.write(path, certificateBytes);

        } catch (Exception e){
            e.printStackTrace();
        }
    }

}
