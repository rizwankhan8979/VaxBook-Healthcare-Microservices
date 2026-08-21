package AppointmentService.Controller;

import AppointmentService.DTOs.AppointmentReqDto;
import AppointmentService.Service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;


    @PostMapping("/book")
    public ResponseEntity<String> bookAppointment(@RequestBody AppointmentReqDto appointmentReqDto) {
            String result = appointmentService.bookAppointment(appointmentReqDto);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

    }


    @GetMapping("/getAll")
    public ResponseEntity<List<Map<String, Object>>> getAllAppointments() {
            List<Map<String, Object>> bookings = appointmentService.getAllAppointments();
            return ResponseEntity.ok(bookings);
    }


    @GetMapping("/get/{userId}")
    public ResponseEntity<List<Map<String, Object>>> getMyBookings(@PathVariable Long userId) {
        List<Map<String, Object>> bookings =
                appointmentService.getMyBookings(userId);
        return ResponseEntity.ok(bookings);
    }


    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Map<String, Object>>> getAppointmentsByDoctorId(@PathVariable Long doctorId) {
            List<Map<String, Object>> bookings =
                    appointmentService.getAppointmentsByDoctorId(doctorId);
            return ResponseEntity.ok(bookings);
    }


    @DeleteMapping("/delete/{appointmentId}")
    public ResponseEntity<String> cancelAppointment(@PathVariable Long appointmentId) {
            String result = appointmentService.cancelAppointment(appointmentId);
            return ResponseEntity.ok(result);
    }



}
