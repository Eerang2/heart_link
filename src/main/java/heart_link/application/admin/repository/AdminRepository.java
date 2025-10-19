package heart_link.application.admin.repository;

import heart_link.application.admin.repository.entity.AdminEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AdminRepository extends CrudRepository<AdminEntity, Long> {
    Optional<AdminEntity> findByEmail(String email);
}
