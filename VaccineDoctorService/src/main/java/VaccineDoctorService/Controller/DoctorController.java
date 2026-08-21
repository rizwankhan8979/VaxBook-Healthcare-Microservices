package VaccineDoctorService.Controller;

import VaccineDoctorService.DTOs.AssociateDocDto;
import VaccineDoctorService.DTOs.DoctorResponseDto;
import VaccineDoctorService.Entity.Doctor;
import VaccineDoctorService.Service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;


    @PostMapping("/add")
    public ResponseEntity<DoctorResponseDto> addDoctor(@RequestBody Doctor doctor) {
        DoctorResponseDto response = doctorService.addDoctor(doctor);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
    }


    @PostMapping("/associateWithCenter")
    public ResponseEntity<String> associateDoctor(@RequestBody AssociateDocDto associateDocDto) {
            String result = doctorService.associateDoctor(associateDocDto);
            return ResponseEntity
                    .ok(result);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<DoctorResponseDto>> getAllDoctors() {
            List<DoctorResponseDto> doctorList = doctorService.getAllDoctors();
            return ResponseEntity.ok(doctorList);

    }


    // GET DOCTOR BY ID (For Appointment Service)
    @GetMapping("/get/{id}")
    public ResponseEntity<DoctorResponseDto> getDoctorById(@PathVariable Long id) {
        DoctorResponseDto doctor = doctorService.getDoctorById(id);
            return ResponseEntity.ok(doctor);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id){
        doctorService.deleteById(id);
        return ResponseEntity.ok("Doctor Deleted.");
    }


}
