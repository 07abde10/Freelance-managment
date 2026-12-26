package ui.web;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import util.Connexion;

@SpringBootApplication
public class FreelanceManagerApplication {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    public static void main(String[] args) {
        SpringApplication.run(FreelanceManagerApplication.class, args);
    }

    @PostConstruct
    public void init() {
        Connexion.setConfig(dbUrl, dbUser, dbPassword);
    }
}
