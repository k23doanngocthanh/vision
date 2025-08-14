package com.spring.io.qr.vision;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VisionApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(VisionApplication.class);
		
		// Nếu có command line arguments và không phải "server", chạy ở CLI mode
		if (args.length > 0 && !"server".equals(args[0])) {
			app.setWebApplicationType(WebApplicationType.NONE);
		}
		
		app.run(args);
	}

}
