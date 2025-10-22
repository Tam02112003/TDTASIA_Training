package unit.tdtasia.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unit.tdtasia.demo.entity.UserKey;

import java.util.Optional;

@Repository
public interface UserKeyRepository extends JpaRepository<UserKey, Long> {
    Optional<UserKey> findByUsername(String username);
}
