package com.example.gestorTareas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class GestordeTareasApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestordeTareasApplication.class, args);
		
				// --- CÓDIGO PARA GENERAR Y MOSTRAR LA CONTRASEÑA ENCRIPTADA ---
				// Úsalo solo cuando necesites el hash para insertarlo manualmente en la DB.
				// Luego, puedes comentar o eliminar estas líneas.

		/*		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		        String rawPassword = "admin1234"; // ¡Cambia esta contraseña!
		        String encodedPassword = encoder.encode(rawPassword);
		        System.out.println("------------------------------------------------------------------");
		        System.out.println("Contraseña encriptada para '" + rawPassword + "': " + encodedPassword);
		        System.out.println("------------------------------------------------------------------");
				// ------------------------------------------------------------------
        */
	}

}
