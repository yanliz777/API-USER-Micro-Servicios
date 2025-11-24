package com.jwt.yf.demojwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Clase principal de la aplicación
 * @EnableAsync: Habilita la ejecución asíncrona de métodos anotados con @Async
 *               Esto permite que el envío de emails se haga en segundo plano
 */
@SpringBootApplication
@EnableAsync  // Habilitamos procesamiento asíncrono para emails
public class DemoJwtApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoJwtApplication.class, args);
	}

}
