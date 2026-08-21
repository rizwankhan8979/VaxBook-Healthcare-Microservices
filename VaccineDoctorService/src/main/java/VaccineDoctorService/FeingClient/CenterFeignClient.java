package VaccineDoctorService.FeingClient;


import VaccineDoctorService.DTOs.VaccinationCenterDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VACCINECENTERSERVICE", url = "http://localhost:8082/vaccinecenter")
public interface CenterFeignClient {

    @GetMapping("/get/{id}")
    VaccinationCenterDto getCenterById(@PathVariable("id") Long id);

}
