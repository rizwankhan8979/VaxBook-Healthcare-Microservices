package VaccineDoseService.DTOs;

import lombok.Data;

@Data
public class DoseReqDto {
    private Long userId;
    private String mobileNo;
    private Long doctorId;
    private Long vaccineId;
    private String vialNumber;
}
