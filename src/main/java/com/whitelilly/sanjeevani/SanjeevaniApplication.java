package com.whitelilly.sanjeevani;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableCaching
@EnableScheduling
@EntityScan(basePackages = {
        "com.whitelilly.sanjeevani.modules.user.model.entity",
        "com.whitelilly.sanjeevani.modules.health.model.entity",
        "com.whitelilly.sanjeevani.modules.gamification.model.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.whitelilly.sanjeevani.modules.user.repository",
        "com.whitelilly.sanjeevani.modules.health.repository",
        "com.whitelilly.sanjeevani.modules.gamification.repository"
})
public class SanjeevaniApplication {

	public static void main(String[] args) {
		SpringApplication.run(SanjeevaniApplication.class, args);
	}

}
