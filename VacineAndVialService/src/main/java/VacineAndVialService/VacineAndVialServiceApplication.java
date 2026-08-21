package VacineAndVialService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VacineAndVialServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VacineAndVialServiceApplication.class, args);
		System.out.println("Vaccine and Vial Serice has been Started.");
	}

}
