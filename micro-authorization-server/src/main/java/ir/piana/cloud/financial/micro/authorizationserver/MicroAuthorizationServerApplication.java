package ir.piana.cloud.financial.micro.authorizationserver;

import ir.piana.cloud.financial.micro.authorizationserver.config.JKSPropertiesConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaRepositories
@EnableConfigurationProperties({
        JKSPropertiesConfiguration.class
})
public class MicroAuthorizationServerApplication {

    public static void main(String[] args) throws ClassNotFoundException {
        SpringApplication.run(MicroAuthorizationServerApplication.class, args);
    }
}
