package AppointmentService.DTOs;

import lombok.Data;

@Data
public class VaccineDto {

    private Long id;
    private String vaccineName;
    private String batchNumber;
    private Long doctorId;

}
