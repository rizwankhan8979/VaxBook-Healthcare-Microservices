package VaccineCertificateService.Repository;

import VaccineCertificateService.Entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByCertificateNo(String certificateNo);
    List<Certificate> findByUserId(Long userId);
    List<Certificate> findByUserMobileNo(String userMobileNo);
}
