package in.hellomohit.gatekeeper.gateway.repository;

import in.hellomohit.gatekeeper.gateway.entity.Organization;
import in.hellomohit.gatekeeper.gateway.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsBySlugIgnoreCase(String slug);
    List<Organization> findAllByStatusNot(OrganizationStatus status);
    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus status);
}
