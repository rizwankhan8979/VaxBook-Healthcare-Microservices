package VaccineDoseService.FeignClient;

import VaccineDoseService.DTOs.DoctorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VaccineDoctorService", url = "http://localhost:8084/doctor")
public interface DoctorFeignClient {

    @GetMapping("/get/{id}")
    DoctorDto getDoctorById(@PathVariable("id") Long id);
}
