package pt.ulisboa.tecnico.surething.certificaterequester;

import com.google.protobuf.ByteString;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import eu.surething_project.core.SureThing;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class RequesterCommandLineRunner implements CommandLineRunner {

    @Value("${name:null}")
    private String name;

    @Override
    public void run(String...args) {
        try {

            ProcessBuilder processBuilderKey = new ProcessBuilder();
            processBuilderKey.command("cmd.exe", "/c", "openssl genrsa -out ..\\" + name + "\\src\\main\\resources\\" + name + ".key 2048");

            Process processKey = processBuilderKey.start();

            StringBuilder outputKey = new StringBuilder();

            BufferedReader readerKey = new BufferedReader(
                    new InputStreamReader(processKey.getInputStream()));

            String lineKey;
            while ((lineKey = readerKey.readLine()) != null) {
                outputKey.append(lineKey + "\n");
            }

            int exitValKey = processKey.waitFor();
            if (exitValKey == 0) {
                SLF4J.logger.info("Success!");
                SLF4J.logger.info(String.valueOf(outputKey));
            } else {
                //abnormal...
            }



            ProcessBuilder processBuilderCSR = new ProcessBuilder();
            processBuilderCSR.command("cmd.exe", "/c", "openssl req -new -sha256 -key ..\\" + name + "\\src\\main\\resources\\" + name + ".key -subj \"/C=PT/O=IST/OU=IST/CN=localhost\" -out ..\\" + name + "\\src\\main\\resources\\" + name + ".csr");

            Process processCSR = processBuilderCSR.start();

            StringBuilder outputCSR = new StringBuilder();

            BufferedReader readerCSR = new BufferedReader(
                    new InputStreamReader(processCSR.getInputStream()));

            String lineCSR;
            while ((lineCSR = readerCSR.readLine()) != null) {
                outputCSR.append(lineCSR + "\n");
            }

            int exitValCSR = processCSR.waitFor();
            if (exitValCSR == 0) {
                SLF4J.logger.info("Success!");
                SLF4J.logger.info(String.valueOf(outputCSR));
            } else {
                //abnormal...
            }

            Path path = Paths.get("..\\" + name + "\\src\\main\\resources\\" + name + ".csr");
            byte[] csrByteArray = Files.readAllBytes(path);

            /*SureThing.CertificateProto certificate = SureThing.CertificateProto.newBuilder()
                    .setCertificate(ByteString.copyFrom(csrByteArray)).build();*/

            SureThing.CertificateSigningRequestProto csrProto = SureThing.CertificateSigningRequestProto.newBuilder()
                    .setCertificateSigningRequest(ByteString.copyFrom(csrByteArray))
                    .setName(name).build();

            URL url = new URL("https://localhost:8447/api/v1/ca");

            HttpURLConnection connPost = (HttpURLConnection) url.openConnection();

            connPost.setRequestMethod("POST");
            connPost.setRequestProperty("Content-Type", "application/x-protobuf");
            connPost.setRequestProperty("Accept", "application/x-protobuf");
            connPost.setDoOutput(true);
            connPost.connect();


            OutputStream os = connPost.getOutputStream();
            os.write(csrProto.toByteArray());
            os.flush();
            os.close();
            //int responseCode = connPost.getResponseCode();
            //InputStream is = connPost.getInputStream();

            SureThing.CertificateProto certificateProto = SureThing.CertificateProto.parseFrom(connPost.getInputStream());
            SLF4J.logger.info(String.valueOf(certificateProto));

            File cert = new File("..\\" + name + "\\src\\main\\resources\\" + name + ".crt");
            FileOutputStream outputStream = new FileOutputStream(cert);
            outputStream.write(certificateProto.getCertificate().toByteArray());


            ProcessBuilder processBuilderP12 = new ProcessBuilder();
            processBuilderP12.command("cmd.exe", "/c", "openssl pkcs12 -export -inkey ..\\" + name + "\\src\\main\\resources\\" + name + ".key -in ..\\" + name + "\\src\\main\\resources\\" + name + ".crt -name " + name + "Cert -out ..\\" + name + "\\src\\main\\resources\\" + name + ".p12 -passout \"pass:" + name + "\"");

           Process processP12 = processBuilderP12.start();

            StringBuilder outputP12 = new StringBuilder();

            BufferedReader readerP12 = new BufferedReader(
                    new InputStreamReader(processP12.getInputStream()));

            String lineP12;
            while ((lineP12 = readerP12.readLine()) != null) {
                outputP12.append(lineP12 + "\n");
            }

            int exitValP12 = processP12.waitFor();
            if (exitValP12 == 0) {
                SLF4J.logger.info("Success!");
                SLF4J.logger.info(String.valueOf(outputP12));
            } else {
                //abnormal...
            }

        } catch (Exception e){
            e.printStackTrace();
        }
    }

}
