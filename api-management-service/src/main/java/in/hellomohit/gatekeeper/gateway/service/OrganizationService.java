package in.hellomohit.gatekeeper.gateway.service;

import in.hellomohit.gatekeeper.gateway.DTO.requestDto.OrganizationRequest;
import in.hellomohit.gatekeeper.gateway.DTO.requestDto.TanentAdminRequest;
import in.hellomohit.gatekeeper.gateway.DTO.requestDto.OrganizationStatusRequest;
import in.hellomohit.gatekeeper.gateway.DTO.requestDto.TanentOrganizationRequest;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.OrganizationResponse;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.TenantAdminResponse;
import in.hellomohit.gatekeeper.gateway.entity.ManagementUser;
import in.hellomohit.gatekeeper.gateway.entity.Organization;
import in.hellomohit.gatekeeper.gateway.entity.OrganizationStatus;
import in.hellomohit.gatekeeper.gateway.entity.Role;
import in.hellomohit.gatekeeper.gateway.exception.ApiException;
import in.hellomohit.gatekeeper.gateway.repository.ManagementUserRepository;
import in.hellomohit.gatekeeper.gateway.repository.OrganizationRepository;
import in.hellomohit.gatekeeper.gateway.repository.RoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements organization and tenant-administrator management operations.
 */
@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantContext tenantContext;

    /**
     * Creates an organization service with its repositories and security dependencies.
     *
     * @param organizationRepository repository used to persist organizations
     * @param managementUserRepository repository used to persist management users
     * @param roleRepository repository used to locate tenant-administrator roles
     * @param passwordEncoder encoder available for secure password handling
     */
    public OrganizationService(OrganizationRepository organizationRepository,
                               ManagementUserRepository managementUserRepository,
                               RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                               TenantContext tenantContext) {
        this.organizationRepository = organizationRepository;
        this.managementUserRepository = managementUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantContext = tenantContext;
    }

    // Organization CRUD operations.

    /**
     * Creates a new organization in the pending status.
     *
     * @param organizationRequest organization details to create
     * @return the created organization response
     */
    @Transactional
    public OrganizationResponse create(OrganizationRequest organizationRequest) {
        checkUnique(organizationRequest.getName(), organizationRequest.getSlug(),null);

        Organization organization = new Organization();
        organization.setName(organizationRequest.getName());
        organization.setSlug(organizationRequest.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepository.save(organization);

        return OrganizationResponse.from(organization);
    }

    /**
     * Retrieves all organizations that have not been soft-deleted.
     *
     * @return organization responses
     */
    @Transactional
    public List<OrganizationResponse> findAll() {
        List<OrganizationResponse> responses = new ArrayList<OrganizationResponse>();
        for (Organization organization : organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
            responses.add(OrganizationResponse.from(organization));
        }
        return responses;
    }

    /**
     * Retrieves an organization by identifier.
     *
     * @param id organization identifier
     * @return the matching organization response
     */
    @Transactional
    public OrganizationResponse findById(Long id) {
        Organization organization = getOrganization(id);
        return OrganizationResponse.from(organization);
    }

    /**
     * Updates an existing organization's name and slug.
     *
     * @param id organization identifier
     * @param organizationRequest updated organization details
     * @return the updated organization response
     */
    @Transactional
    public OrganizationResponse update(Long id, OrganizationRequest organizationRequest) {
        checkUnique(organizationRequest.getName(), organizationRequest.getSlug(), id);

        Organization organization = getOrganization(id);

        organization.setName(organizationRequest.getName());
        organization.setSlug(organizationRequest.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        return OrganizationResponse.from(organization);
    }

    /**
     * Changes an organization's lifecycle status.
     *
     * @param id organization identifier
     * @param status new organization status
     * @return the updated organization response
     */
    @Transactional
    public OrganizationResponse changeStatus(Long id, OrganizationStatusRequest status) {
        Organization organization = getOrganization(id);
        organization.setStatus(status.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());
        return OrganizationResponse.from(organization);
    }

    /**
     * Soft-deletes an organization.
     *
     * @param id organization identifier
     */
    @Transactional
    public void delete(Long id) {
        Organization organization = getOrganization(id);
        organization.setStatus(OrganizationStatus.DELETED);
        organization.setUpdatedAt(LocalDateTime.now());
    }

    // Tenant-administrator CRUD operations.

    /**
     * Creates the tenant administrator for an organization.
     *
     * @param organizationId organization identifier
     * @param tanentAdminRequest tenant-administrator details
     * @return the organization response
     */
    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TanentAdminRequest tanentAdminRequest) {
        Organization organization = getOrganization(organizationId);
        if(managementUserRepository.findByOrganizationId(organizationId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This organization already has a tenant administrator");
        }

        if(managementUserRepository.existsByUsername(tanentAdminRequest.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Tenant Role is missing"));

        ManagementUser managementUser = new ManagementUser();
        managementUser.setUsername(tanentAdminRequest.getUsername());
        managementUser.setPasswordHash(passwordEncoder.encode(tanentAdminRequest.getPasswordHash()));
        managementUser.setOrganization(organization);
        managementUser.setEnabled(tanentAdminRequest.isEnabled());
        managementUser.setRole(role);
        managementUser.setCreatedAt(LocalDateTime.now());
        managementUser.setUpdatedAt(LocalDateTime.now());

        managementUserRepository.save(managementUser);

        return TenantAdminResponse.from(managementUser);
    }

    /**
     * Retrieves an organization's tenant administrator.
     *
     * @param organizationId organization identifier
     * @return the tenant-administrator response
     */
    @Transactional
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.from(getTenantAdminEntity(organizationId));
    }

    /**
     * Updates an organization's tenant-administrator account.
     *
     * @param organizationId organization identifier
     * @param tanentAdminRequest updated tenant-administrator details
     * @return the updated tenant-administrator response
     */
    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TanentAdminRequest tanentAdminRequest) {
        ManagementUser user = getTenantAdminEntity(organizationId);

        if(user.getUsername().equals(tanentAdminRequest.getUsername()) || managementUserRepository.existsByUsername(tanentAdminRequest.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        user.setUsername(tanentAdminRequest.getUsername());
        user.setPasswordHash(passwordEncoder.encode(tanentAdminRequest.getPasswordHash()));
        user.setEnabled(tanentAdminRequest.isEnabled());
        user.setUpdatedAt(LocalDateTime.now());

        return TenantAdminResponse.from(user);
    }

    /**
     * Deletes an organization's tenant-administrator account.
     *
     * @param organizationId organization identifier
     */
    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        ManagementUser user = getTenantAdminEntity(organizationId);
        managementUserRepository.delete(user);
    }

    @Transactional
    public OrganizationResponse getOwnOrganization() {
        return OrganizationResponse.from(tenantContext.getOrganization());
    }

    @Transactional
    public OrganizationResponse updateOwnOrganization(TanentOrganizationRequest tanentOrganizationRequest) {
        Organization organization = tenantContext.getOrganization();

        if(!organization.getName().equals(tanentOrganizationRequest.getName()) && organizationRepository.existsByNameIgnoreCase(tanentOrganizationRequest.getName())) {
            throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
        }
        organization.setName(tanentOrganizationRequest.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        return OrganizationResponse.from(organization);
    }

    private ManagementUser getTenantAdminEntity(Long organizationId) {
        return managementUserRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant admin not found"));
    }

    private Organization getOrganization(Long id) {
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }

    private void checkUnique(String name, String slug, Long currentOrganizationId) {
        if(organizationRepository.existsByNameIgnoreCase(name)) {
            Organization organization = currentOrganizationId == null ? null : organizationRepository.findById(currentOrganizationId).orElse(null);

            if(organization == null || !organization.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Organization name must be unique");
            }
        }

        if (organizationRepository.existsBySlugIgnoreCase(slug)) {
            Organization organization = currentOrganizationId == null ? null : organizationRepository.findById(currentOrganizationId).orElse(null);
            if(organization == null || !organization.getSlug().equalsIgnoreCase(slug)) {
                throw new IllegalArgumentException("Organization slug must be unique");
            }
        }
    }
}
