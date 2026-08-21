package VacineAndVialService.Entity;

import VacineAndVialService.Enum.VialStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "vials")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Vial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String vialNumber;

    private Long remainingDoses;

    @Enumerated(EnumType.STRING)
    private VialStatus status = VialStatus.AVAILABLE;

    @ManyToOne
    @JoinColumn(name = "vaccine_id")
    @JsonIgnoreProperties("vials")
    private Vaccine vaccine;

}
