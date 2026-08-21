package VacineAndVialService.Repository;

import VacineAndVialService.Entity.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
    Optional<Vaccine> findByBatchNumber(String batchNumber);
    List<Vaccine> findByDoctorId(Long doctorId);
}
