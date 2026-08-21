package VacineAndVialService.DTOs;

import VacineAndVialService.Enum.VialStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vial_InfoFor_VaccineDto {
    private Long id;
    private String vialNumber; // Unique Barcode (e.g. BATCH-909-VIAL-001)
    private Long remainingDoses;
    private VialStatus status; // AVAILABLE, EXHAUSTED, EXPIRED

}
