package AppointmentService.FeignClient;

import AppointmentService.DTOs.AppointmentEmailDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "NotificationService", url = "http://localhost:8089/notification")
public interface NotificationFeignClient {

    @PostMapping("/appointmentmessage")
    ResponseEntity<String> sendAppointmentMessage(@RequestBody AppointmentEmailDto appointmentEmailDto);
}
