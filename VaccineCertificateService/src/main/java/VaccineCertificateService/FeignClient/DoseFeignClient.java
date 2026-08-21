package VaccineCertificateService.FeignClient;

import VaccineCertificateService.DTOs.DoseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "VaccineDoseService", url = "http://localhost:8086/dose")
public interface DoseFeignClient {

    @GetMapping("/user/{userId}")
    List<DoseDto> getDosesByUserId(@PathVariable("userId") Long userId);

    @GetMapping("/mobile/{mobileNo}")
    List<DoseDto> getDosesByMobile(@PathVariable("mobileNo") String mobileNo);
}
