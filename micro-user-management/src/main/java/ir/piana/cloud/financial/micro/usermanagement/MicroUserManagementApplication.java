package ir.piana.cloud.financial.micro.usermanagement;

import ir.piana.cloud.financial.micro.usermanagement.config.ApplicationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
@EnableDiscoveryClient
@EnableConfigurationProperties(ApplicationProperties.class)
public class MicroUserManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroUserManagementApplication.class, args);
    }
}
