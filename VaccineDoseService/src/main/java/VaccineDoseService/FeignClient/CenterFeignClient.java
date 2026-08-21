package VaccineDoseService.FeignClient;

import VaccineDoseService.DTOs.CenterDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VaccineCenterService", url = "http://localhost:8083/vaccinecenter")
public interface CenterFeignClient {

    @GetMapping("/get/{id}")
    CenterDto getCenterById(@PathVariable("id") Long id);
}
