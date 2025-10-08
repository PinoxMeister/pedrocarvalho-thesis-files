package pt.ulisboa.tecnico.surething.ca;

import com.google.protobuf.ByteString;
import org.springframework.stereotype.Service;
import eu.surething_project.core.SureThing;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PublicKey;

@Service
public class CaService {

    public SureThing.CertificateProto generateCertificate(SureThing.CertificateSigningRequestProto csr) {
        byte[] csrByteArray = csr.getCertificateSigningRequest().toByteArray();
        String name = csr.getName();
        File CSR = new File(".\\src\\main\\resources\\" + name + ".csr");
        try (FileOutputStream outputStream = new FileOutputStream(CSR)) {
            outputStream.write(csrByteArray);

            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.command("cmd.exe", "/c", "openssl x509 -req -in .\\src\\main\\resources\\" + name + ".csr -CA .\\src\\main\\resources\\caCert.crt -CAkey .\\src\\main\\resources\\caPrivateKey.key -CAcreateserial -out .\\src\\main\\resources\\" + name + ".crt -days 500 -sha256");

            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line + "\n");
            }

            int exitVal = process.waitFor();
            if (exitVal == 0) {
                SLF4J.logger.info("Success!");
                SLF4J.logger.info(String.valueOf(output));
            } else {
                //abnormal...
            }

            //File CRT = new File("localhost.crt");
            Path path = Paths.get(".\\src\\main\\resources\\" + name + ".crt");
            byte[] CRT = Files.readAllBytes(path);

            SureThing.CertificateProto certificate = SureThing.CertificateProto.newBuilder()
                    .setCertificate(ByteString.copyFrom(CRT)).build();

            return certificate;
        } catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
