package VaccineDoseService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VaccineDoseServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VaccineDoseServiceApplication.class, args);
		System.out.println("Dose Service Has been Started..");
	}

}

