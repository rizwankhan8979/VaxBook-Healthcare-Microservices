package VaccineApiGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class VaccineApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(VaccineApiGatewayApplication.class, args);
        System.out.println("VaxBook API Gateway Has Been Started Successfully..");
    }

}
