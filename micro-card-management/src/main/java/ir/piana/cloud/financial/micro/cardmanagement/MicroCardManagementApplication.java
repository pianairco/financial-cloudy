package ir.piana.cloud.financial.micro.cardmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import ir.piana.cloud.financial.micro.cardmanagement.config.ApplicationProperties;

@SpringBootApplication
@EnableJpaRepositories
@EnableConfigurationProperties(ApplicationProperties.class)
public class MicroCardManagementApplication {

	public static void main(String[] args) {
			SpringApplication.run(MicroCardManagementApplication.class, args);
	}
}
