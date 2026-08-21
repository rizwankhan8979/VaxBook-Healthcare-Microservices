package VaccineCertificateService.FeignClient;

import VaccineCertificateService.DTOs.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "userService", url = "http://localhost:8081/user")
public interface UserFeignClient {

    @GetMapping("/get-by-id/{userId}")
    UserDto getUserById(@PathVariable("userId") Long userId);

    @GetMapping("/get-by-mobile/{mobileNo}")
    UserDto getUserByMobile(@PathVariable("mobileNo") String mobileNo);
}
