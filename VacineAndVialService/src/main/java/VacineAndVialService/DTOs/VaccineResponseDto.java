package VacineAndVialService.DTOs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VaccineResponseDto {
    private Long id;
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
    private String status;
    private String imageUrl;
    private String description;

    // Doctor Details (OpenFeign se fetch hone ke baad populate hongi)
    private Long doctorId;
    private String doctorName; // e.g. "Dr. Rahul Sharma"

    // Vials Summary & List
    private int totalVialsCount;
    private List<Vial_InfoFor_VaccineDto> vials;

}
