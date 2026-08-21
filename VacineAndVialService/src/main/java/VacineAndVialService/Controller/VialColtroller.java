package VacineAndVialService.Controller;

import VacineAndVialService.DTOs.VialResponseDto;
import VacineAndVialService.Entity.Vial;
import VacineAndVialService.Service.VialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/vial")
public class VialColtroller {


    @Autowired
    private VialService vialService;

    @PostMapping("/add/{vaccineId}/{numberOfVials}")
    public ResponseEntity<String> addManualVials(@PathVariable Long vaccineId,
                                                 @PathVariable Long numberOfVials) {
            String result = vialService.manuallyAddVials(vaccineId, numberOfVials);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);
    }


    @GetMapping("/get/{vialNumber}")
    public ResponseEntity<Vial> scanVial(@PathVariable String vialNumber) {
            Vial vial = vialService.scanVialByNumber(vialNumber);
            return ResponseEntity.ok(vial);
    }


    @PutMapping("/consumeDose/{vialNumber}")
    public ResponseEntity<String> consumeDose(@PathVariable String vialNumber) {
            String result = vialService.consumeDoseFromVial(vialNumber);
            return ResponseEntity.ok(result);
    }


    @DeleteMapping("/delete/{vialNumber}")
    public ResponseEntity<String> deleteByNumber(@PathVariable String vialNumber){
        vialService.deleteById(vialNumber);
        return ResponseEntity.ok("Vial delete Successfull..");
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<VialResponseDto>> getAllVials(){
        List<VialResponseDto> list=vialService.getAllVials();
        return ResponseEntity.ok(list);

    }
}
