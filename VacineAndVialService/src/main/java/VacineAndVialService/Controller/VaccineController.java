package VacineAndVialService.Controller;

import VacineAndVialService.DTOs.VaccineResponseDto;
import VacineAndVialService.Entity.Vaccine;
import VacineAndVialService.Service.VaccineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vaccine")
public class VaccineController {


    @Autowired
    private VaccineService vaccineService;

    @PostMapping("/add")
    public ResponseEntity<VaccineResponseDto> addVaccine(@RequestBody Vaccine vaccine) {
        VaccineResponseDto result = vaccineService.addVaccine(vaccine);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);
    }


    @PostMapping("/associate/{vaccineId}/doctor/{doctorId}")
    public ResponseEntity<String> associateVaccine(@PathVariable Long vaccineId,
                                                   @PathVariable Long doctorId) {
            String result = vaccineService.associateVaccineWithDoctor(vaccineId, doctorId);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<VaccineResponseDto>> getAllVaccines() {
        List<VaccineResponseDto> res=vaccineService.getAllVaccines();
        return ResponseEntity.ok(res);
    }


    @GetMapping("/get/{id}")
    public ResponseEntity<VaccineResponseDto> getVaccineById(@PathVariable Long id) {
        VaccineResponseDto vaccine = vaccineService.getVaccineById(id);
            return ResponseEntity.ok(vaccine);
    }



    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<VaccineResponseDto>> getVaccinesByDoctor(@PathVariable Long doctorId) {
        List<VaccineResponseDto> list=vaccineService.getVaccinesByDoctorId(doctorId);
         return ResponseEntity.ok(list);
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateVaccine(@PathVariable Long id, @RequestBody Vaccine vaccine) {
            String result = vaccineService.updateVaccine(id, vaccine);
            return ResponseEntity.ok(result);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteVaccine(@PathVariable Long id){
        vaccineService.deletebyId(id);
        return ResponseEntity.ok("Vaccine Delete Successfulllu.");
    }


}
