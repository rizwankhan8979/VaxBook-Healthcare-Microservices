package VaccineDoseService.Repository;

import VaccineDoseService.Entity.Dose;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoseRepository extends JpaRepository<Dose, Long> {
    List<Dose> findByUserId(Long userId);
    List<Dose> findByUserMobileNo(String userMobileNo);
    Optional<Dose> findByCertificateNo(String certificateNo);
    long countByUserId(Long userId);
}
