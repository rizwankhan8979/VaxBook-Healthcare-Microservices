package VaccineDoctorService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VaccineDoctorServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VaccineDoctorServiceApplication.class, args);
		System.out.println("Doctor Service Has Been Started..");
	}

}
