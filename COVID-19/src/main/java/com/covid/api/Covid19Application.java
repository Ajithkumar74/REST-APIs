package com.covid.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.covid.api.model.CovidEntry;
import com.covid.api.repository.CovidRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
@SpringBootApplication
public class Covid19Application {

	public static void main(String[] args) {
		SpringApplication.run(Covid19Application.class, args);
	}
	

    /**
     * Seeds the H2 in-memory database with sample COVID data on startup.
     */
    @Bean
    CommandLineRunner seedData(CovidRepository repository) {
        return args -> {
            repository.save(new CovidEntry("United States", 574000, 95000, 3200000));
            repository.save(new CovidEntry("Brazil",        320000, 72000, 2800000));
            repository.save(new CovidEntry("India",         450000, 48000, 4100000));
            repository.save(new CovidEntry("Russia",        210000, 31000, 1900000));
            repository.save(new CovidEntry("France",        180000, 29000, 1600000));
            repository.save(new CovidEntry("Germany",       140000, 22000, 1400000));
            repository.save(new CovidEntry("Spain",         125000, 20000, 1300000));
            repository.save(new CovidEntry("Italy",         115000, 18500, 1250000));
            repository.save(new CovidEntry("UK",            100000, 17000, 1100000));
            repository.save(new CovidEntry("Mexico",         90000, 15000,  950000));
        };
    }
}
