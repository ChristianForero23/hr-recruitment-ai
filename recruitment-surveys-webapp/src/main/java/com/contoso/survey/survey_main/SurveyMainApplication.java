package com.contoso.survey.survey_main;

import java.util.Collections;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SurveyMainApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(SurveyMainApplication.class);
        String port = System.getenv("PORT");
        if (port != null) {
            app.setDefaultProperties(Collections.singletonMap("server.port", port));
        }

        app.run(args);
        System.out.println("Application started on port: " + port);
	}
}
