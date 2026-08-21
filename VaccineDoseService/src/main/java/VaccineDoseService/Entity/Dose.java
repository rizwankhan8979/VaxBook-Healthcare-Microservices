package VaccineDoseService.Entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "doses")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Dose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String userMobileNo;
    private String userName;

    private Long doctorId;
    private String doctorName;

    private Long centerId;
    private String centerName;

    private Long vaccineId;
    private String vaccineName;

    private String vialNumber;

    private int doseNumber; // 1 for Dose 1, 2 for Dose 2

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vaccinationDate;

    private String certificateNo;
    private String status = "COMPLETED";
}
