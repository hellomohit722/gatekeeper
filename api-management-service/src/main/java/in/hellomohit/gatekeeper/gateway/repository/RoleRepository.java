package in.hellomohit.gatekeeper.gateway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import in.hellomohit.gatekeeper.gateway.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
