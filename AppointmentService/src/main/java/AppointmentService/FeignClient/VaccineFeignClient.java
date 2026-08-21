package AppointmentService.FeignClient;

import AppointmentService.DTOs.VaccineDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VACINEANDVIALSERVICE", url = "http://localhost:8084/vaccine")
public interface VaccineFeignClient {

    @GetMapping("/get/{id}")
    VaccineDto getVaccineById(@PathVariable("id") Long id);


}