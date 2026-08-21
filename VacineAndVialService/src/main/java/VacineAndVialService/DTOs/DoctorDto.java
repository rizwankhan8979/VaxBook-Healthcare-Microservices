package VacineAndVialService.DTOs;

import lombok.Data;

@Data
public class DoctorDto {
    private Long docId;
    private String name;
    private String emailId;
    private Long centerId;
}
