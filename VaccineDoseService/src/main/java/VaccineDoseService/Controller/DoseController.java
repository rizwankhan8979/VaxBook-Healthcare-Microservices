package VaccineDoseService.Controller;

import VaccineDoseService.DTOs.DoseReqDto;
import VaccineDoseService.DTOs.DoseResponseDto;
import VaccineDoseService.Service.DoseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dose")
public class DoseController {

    @Autowired
    private DoseService doseService;

    @PostMapping("/take")
    public ResponseEntity<DoseResponseDto> takeDose(@RequestBody DoseReqDto reqDto) {
        DoseResponseDto response = doseService.takeDose(reqDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DoseResponseDto>> getDosesByUserId(@PathVariable Long userId) {
        List<DoseResponseDto> list = doseService.getDosesByUserId(userId);
        return ResponseEntity.ok(list);
    }


    @GetMapping("/mobile/{mobileNo}")
    public ResponseEntity<List<DoseResponseDto>> getDosesByMobile(@PathVariable String mobileNo) {
        List<DoseResponseDto> list = doseService.getDosesByMobile(mobileNo);
        return ResponseEntity.ok(list);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<DoseResponseDto>> getAllDoses() {
        List<DoseResponseDto> list = doseService.getAllDoses();
        return ResponseEntity.ok(list);
    }


}
