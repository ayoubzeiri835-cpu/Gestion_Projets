package org.example.gestionProjets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class GestionProjetsApplication {

	 public static void main(String[] args) {
	        SpringApplication.run(GestionProjetsApplication.class, args);
	        System.out.println("========================================");
	        System.out.println("Application démarrée avec succès !");
	        System.out.println("Accédez au dashboard: http://localhost:8080/login");
	        System.out.println("========================================");
	      
 	    }

}
