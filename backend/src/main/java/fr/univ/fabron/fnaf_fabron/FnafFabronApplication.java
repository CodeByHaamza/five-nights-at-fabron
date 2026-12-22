package fr.univ.fabron.fnaf_fabron;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Les joueurs se connectent par jeton : le compte « user » que Spring crée par défaut est inutile.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class FnafFabronApplication {

	public static void main(String[] args) {
		SpringApplication.run(FnafFabronApplication.class, args);
	}

}
