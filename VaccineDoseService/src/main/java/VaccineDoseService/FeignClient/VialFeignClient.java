package VaccineDoseService.FeignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "VacineAndVialService", url = "http://localhost:8085/vial")
public interface VialFeignClient {

    @PutMapping("/consumeDose/{vialNumber}")
    String consumeDose(@PathVariable("vialNumber") String vialNumber);
}
