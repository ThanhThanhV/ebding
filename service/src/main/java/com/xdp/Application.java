package com.xdp;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.xdp.lib.annotation.EnableStringTrim;
import com.xdp.lib.annotation.GlobalException;

@SpringBootApplication(scanBasePackages = {"com.xdp"})
@EnableScheduling
@EnableStringTrim
@GlobalException
@EnableAsync
@EnableJpaRepositories({"com.xdp"})
@EntityScan(basePackages = {"com.xdp"})
@OpenAPIDefinition(info = @Info(title = "ebidding-service-v2", version = "0.1", description = "EBidding"))
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
