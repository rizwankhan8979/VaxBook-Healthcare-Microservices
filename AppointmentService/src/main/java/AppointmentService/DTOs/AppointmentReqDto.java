package AppointmentService.DTOs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalTime;
import java.util.Date;

@Data
public class AppointmentReqDto {
    private Long userId;
    private Long docId;
    private Long vaccineId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date appointmentDate;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime appointmentTime;
}
