package VaccineDoctorService.Entity;

import VaccineDoctorService.Enum.Gender;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "doctor")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long docId;

    private String name;

    private int age;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(unique = true, nullable = false)
    private String email;

    // Foreign Key Reference to Center ID in Center Microservice
    private Long centerId;

}
