package AppointmentService.FeignClient;

import AppointmentService.DTOs.CenterDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "VACCINECERTIFICATESERVICE", url = "http://localhost:8082/vaccinecenter")
public interface CenterFeignClient {

    @GetMapping("/get/{id}")
    CenterDto getCenterById(@PathVariable("id") Long id);

}
