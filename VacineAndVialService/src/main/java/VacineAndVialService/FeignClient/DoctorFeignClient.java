package VacineAndVialService.FeignClient;

import VacineAndVialService.DTOs.DoctorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VACCINEDOCTORSERVICE", url = "http://localhost:8083/doctor")
public interface DoctorFeignClient {

    @GetMapping("/get/{id}")
    DoctorDto getDoctorById(@PathVariable("id") Long id);
}