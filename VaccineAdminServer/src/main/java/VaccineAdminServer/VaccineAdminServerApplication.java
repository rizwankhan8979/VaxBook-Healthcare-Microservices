package VaccineAdminServer;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAdminServer
public class VaccineAdminServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(VaccineAdminServerApplication.class, args);
		System.out.println("Admin Server Has Been Started..");
	}

}
