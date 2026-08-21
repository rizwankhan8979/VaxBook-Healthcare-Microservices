package VaccineDoseService.FeignClient;

import VaccineDoseService.DTOs.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "userService", url = "http://localhost:8081/user")
public interface UserFeignClient {

    @GetMapping("/get-by-mobile/{mobileNo}")
    UserDto getUserByMobile(@PathVariable("mobileNo") String mobileNo);

    @GetMapping("/get-by-id/{userId}")
    UserDto getUserById(@PathVariable("userId") Long userId);

    @PutMapping("/update-vaccination-status/{userId}")
    UserDto updateVaccinationStatus(@PathVariable("userId") Long userId, @RequestParam("status") boolean status);
}
