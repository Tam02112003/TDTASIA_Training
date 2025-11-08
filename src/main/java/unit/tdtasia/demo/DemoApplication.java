package unit.tdtasia.demo;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.StandardEnvironment;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		String stage = System.getenv("STAGE");
		if (stage == null || stage.isEmpty()) stage = "dev";

		String envFilePath = "env" + File.separator + ".env." + stage;
		System.out.println("Loading environment variables from: " + envFilePath);

		Dotenv dotenv = Dotenv.configure()
				.filename(envFilePath)
				.ignoreIfMissing()
				.load();

		Map<String, Object> envMap = new HashMap<>();
		dotenv.entries().forEach(entry -> {
			String key = entry.getKey();
			String value = entry.getValue();
			if (key.toLowerCase().matches(".*(secret|password|key|token).*")) {
				System.out.println("Loaded env: " + key + "=********");
			} else {
				System.out.println("Loaded env: " + key + "=" + value);
			}
			envMap.put(key, value);
		});
		envMap.put("STAGE", stage);

		try {
			Path logPath = Path.of("logs", stage.toLowerCase());
			Files.createDirectories(logPath);
			System.out.println("Log directory: " + logPath.toAbsolutePath());
		} catch (Exception e) {
			System.err.println("Failed to create log directory: " + e.getMessage());
		}

		System.out.println("\n===================================");
		System.out.println(" Starting TDT Demo Application");
		System.out.println(" Environment: " + stage);
		System.out.println("===================================\n");

		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.addInitializers(ctx -> {
			StandardEnvironment env = (StandardEnvironment) ctx.getEnvironment();
			MutablePropertySources sources = env.getPropertySources();
			sources.addFirst(new MapPropertySource("dotenv", envMap));
		});

		app.run(args);
	}

}
