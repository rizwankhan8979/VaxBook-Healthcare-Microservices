package VacineAndVialService.DTOs;


import VacineAndVialService.Enum.VialStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VialResponseDto {
    private Long id;
    private String vialNumber;
    private Long remainingDoses;
    private VialStatus status;
    private Vaccine_InfoFor_VialDto vaccineInfo;

}
