package VacineAndVialService.Repository;

import VacineAndVialService.Entity.Vial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VialRepository extends JpaRepository<Vial, Long> {
    Optional<Vial> findByVialNumberIgnoreCase(String vialNumber);
    // Count existing vials for a vaccine batch
    long countByVaccineId(Long vaccineId);
}
