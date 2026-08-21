package VaccineCenterService.Controller;

import VaccineCenterService.DTOs.RequestDtos.CenterUpdateRequestDto;
import VaccineCenterService.DTOs.ResponseDtos.CenterResponseDto;
import VaccineCenterService.Entity.VaccinationCenter;
import VaccineCenterService.Service.VaccinationCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vaccinecenter")
public class VaccinationCenterController {


    @Autowired
    private VaccinationCenterService vaccinationService;

    @PostMapping("/add")
    public ResponseEntity<CenterResponseDto> addCenter(@RequestBody VaccinationCenter vaccinationCenter) {
        CenterResponseDto result =
                vaccinationService.addVaccinationCenter(vaccinationCenter);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CenterResponseDto> upadteCenterData(@PathVariable Long id,
                                             @RequestBody CenterUpdateRequestDto updateRequestDto){
        CenterResponseDto res=vaccinationService.updateCenter(id, updateRequestDto);
        return ResponseEntity.ok(res);

    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id){
        vaccinationService.deleteVaccineCenter(id);
        return ResponseEntity.ok("Vaccine Center Deleted.");
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<VaccinationCenter>> getAllCenters() {
            List<VaccinationCenter> list = vaccinationService.getAllVaccinationCenters();
            return ResponseEntity.ok(list);
    }


    // GET CENTER BY ID (Used by Doctor Service / Appointment Service via REST/Feign)
    @GetMapping("/get/{id}")
    public ResponseEntity<VaccinationCenter> getCenterById(@PathVariable Long id) {
            VaccinationCenter center = vaccinationService.getCenterById(id);
            return ResponseEntity.ok(center);

    }


}
