package ir.piana.cloud.financial.micro.usermanagement.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = true)
public class ApplicationProperties {
    private Timeout timeout;
    private String properties;

    @Getter
    @Setter
    public static class Timeout {
        private int customerCreate;
        private int general;
        private int mbAccount;
    }
}
