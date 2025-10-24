package unit.tdtasia.demo;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class DemoApplication {
	static {
		String stage = System.getenv("STAGE");
		if (stage == null || stage.isEmpty()) {
			stage = "dev";
		}
		String envFilePath = "env" + File.separator + ".env." + stage;
		System.out.println("Loading environment variables from: " + envFilePath);
		Dotenv dotenv = Dotenv.configure()
				.filename(envFilePath)
				.ignoreIfMissing()
				.load();
		dotenv.entries().forEach(entry ->
				System.setProperty(entry.getKey(), entry.getValue()));
		System.setProperty("STAGE", stage);
	}

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
