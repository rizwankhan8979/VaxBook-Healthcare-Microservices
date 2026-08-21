package UserService.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import UserService.Entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findFirstByMobileNoOrderByIdAsc(String mobileNo);
    Boolean existsByEmail(String email);
}

