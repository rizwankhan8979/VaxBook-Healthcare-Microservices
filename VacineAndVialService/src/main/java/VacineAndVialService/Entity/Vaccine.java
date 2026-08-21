package VacineAndVialService.Entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "vaccines")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vaccine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vaccineName;
    private String manufacturer;
    private Long dosesRequired;
    private String ageRange;
    private double price;

    @Column(unique = true, nullable = false)
    private String batchNumber;

    private Long totalBatchCapacity;
    private Long dosesPerVial;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date entryDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expiryDate;

    private String imageUrl;
    @Column(length = 1000)
    private String description;

    private String status = "Active";
    // Reference to Doctor ID in Doctor Microservice
    private Long doctorId;

    @OneToMany(mappedBy = "vaccine", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnoreProperties("vaccine")
    private List<Vial> vials = new ArrayList<>();
}
