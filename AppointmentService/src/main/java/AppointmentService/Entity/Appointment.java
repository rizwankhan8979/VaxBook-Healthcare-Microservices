package AppointmentService.Entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;


@Entity
@Table(name = "appointments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Appointment {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign References to Other Microservices
    private Long userId;
    private Long doctorId;
    private Long vaccineId;
    private Long centerId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date appointmentDate;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime appointmentTime;

    private String status = "Confirmed"; // Confirmed, Completed, Cancelled

}
