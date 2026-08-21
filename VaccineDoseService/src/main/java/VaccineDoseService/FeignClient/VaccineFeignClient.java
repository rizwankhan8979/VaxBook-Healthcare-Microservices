package VaccineDoseService.FeignClient;

import VaccineDoseService.DTOs.VaccineDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VacineAndVialService", url = "http://localhost:8085/vaccine")
public interface VaccineFeignClient {

    @GetMapping("/get/{id}")
    VaccineDto getVaccineById(@PathVariable("id") Long id);
}
