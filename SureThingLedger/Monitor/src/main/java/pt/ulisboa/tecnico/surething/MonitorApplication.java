package pt.ulisboa.tecnico.surething;

import eu.surething_project.core.SureThing;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.converter.protobuf.ProtobufHttpMessageConverter;
import pt.ulisboa.tecnico.surething.monitor.LocationProofRepository;
import pt.ulisboa.tecnico.surething.monitor.MonitorService;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@SpringBootApplication
public class MonitorApplication {

	@Autowired
	private MonitorService monitorService;

	private SureThing.LogContentsProto logContents;

	public static void main(String[] args) {
		SpringApplication.run(MonitorApplication.class, args);
	}

	@Bean
	ProtobufHttpMessageConverter protobufHttpMessageConverter() { return new ProtobufHttpMessageConverter(); }

}
