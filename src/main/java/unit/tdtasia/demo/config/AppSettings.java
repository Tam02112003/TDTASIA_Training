package unit.tdtasia.demo.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppSettings {
    private String jwtSecret;
    private long jwtExpirationMs;

    @Getter @Setter
    public static class JWT {
        private String secret;
        private long expirationMs;

    }


}
