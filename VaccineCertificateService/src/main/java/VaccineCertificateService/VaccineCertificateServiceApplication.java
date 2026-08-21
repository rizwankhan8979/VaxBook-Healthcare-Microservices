package VaccineCertificateService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VaccineCertificateServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VaccineCertificateServiceApplication.class, args);
		System.out.println("Vaccine Certificate Service Has Been Started..");
	}

}
