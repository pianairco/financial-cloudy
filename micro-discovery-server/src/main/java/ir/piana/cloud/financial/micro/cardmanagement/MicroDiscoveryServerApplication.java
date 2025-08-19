package ir.piana.cloud.financial.micro.cardmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import ir.piana.cloud.financial.micro.cardmanagement.config.ApplicationProperties;

@SpringBootApplication
@EnableEurekaServer
@EnableJpaRepositories
@EnableConfigurationProperties(ApplicationProperties.class)
public class MicroDiscoveryServerApplication {

	public static void main(String[] args) {
			SpringApplication.run(MicroDiscoveryServerApplication.class, args);
	}
}
