package com.eic.config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Central configuration server. The other services fetch their properties from here at startup,
 * so this one has to be running first.
 * <p>
 * Property files live in {@code resources/configurations}: {@code application.properties} is shared by
 * every service, and {@code <service-name>.properties} holds the settings of a single service.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication
{
	public static void main(String[] args)
	{
		SpringApplication.run(ConfigServerApplication.class, args);
	}

}
