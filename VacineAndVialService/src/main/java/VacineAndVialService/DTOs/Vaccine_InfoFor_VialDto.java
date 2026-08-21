package VacineAndVialService.DTOs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vaccine_InfoFor_VialDto {
    private Long vaccineId;
    private String vaccineName;
    private String manufacturer;
    private Long dosesRequired;
    private String ageRange;
    private double price;
    private String batchNumber;
    private Long totalBatchCapacity;
    private Long dosesPerVial;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date entryDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expiryDate;
}
