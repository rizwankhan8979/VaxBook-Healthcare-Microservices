package AppointmentService.FeignClient;

import AppointmentService.DTOs.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USERSERVICE", url = "http://localhost:8081/user")
public interface UserFeignClient {

    @GetMapping("/get-by-id/{userId}")
    UserDto getUserById(@PathVariable("userId") Long userId);
}
