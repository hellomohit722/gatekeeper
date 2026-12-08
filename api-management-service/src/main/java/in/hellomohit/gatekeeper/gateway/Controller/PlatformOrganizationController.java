package in.hellomohit.gatekeeper.gateway.Controller;


import in.hellomohit.gatekeeper.gateway.DTO.requestDto.OrganizationRequest;
import in.hellomohit.gatekeeper.gateway.DTO.requestDto.OrganizationStatusRequest;
import in.hellomohit.gatekeeper.gateway.DTO.requestDto.TanentAdminRequest;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.OrganizationResponse;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.TenantAdminResponse;
import in.hellomohit.gatekeeper.gateway.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * Provides platform-administrator endpoints for organization and tenant-administrator management.
 */
@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {

    private final OrganizationService organizationService;

    /**
     * Creates a platform organization controller with its service dependency.
     *
     * @param organizationService service used to manage organizations and tenant administrators
     */
    public PlatformOrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // Organization CRUD operations.
    /**
     * Creates an organization.
     *
     * @param organizationRequest organization details to create
     * @return an HTTP 201 response containing the created organization
     */
    @PostMapping
    public ResponseEntity<OrganizationResponse> create(@Valid @RequestBody OrganizationRequest organizationRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(organizationRequest));
    }

    /**
     * Retrieves all organizations that have not been deleted.
     *
     * @return an HTTP 200 response containing the organizations
     */
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> findAll() {
        return ResponseEntity.ok(organizationService.findAll());
    }

    /**
     * Retrieves an organization by its identifier.
     *
     * @param id organization identifier
     * @return an HTTP 200 response containing the organization
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.findById(id));
    }

    /**
     * Updates an existing organization.
     *
     * @param id organization identifier
     * @param organizationRequest updated organization details
     * @return an HTTP 200 response containing the updated organization
     */
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> update(@PathVariable Long id, @Valid @RequestBody OrganizationRequest organizationRequest) {
        return ResponseEntity.ok(organizationService.update(id, organizationRequest));
    }

    /**
     * Soft-deletes an organization.
     *
     * @param id organization identifier
     * @return an HTTP 204 response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organizationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Changes the lifecycle status of an organization.
     *
     * @param id organization identifier
     * @param status new organization status
     * @return an HTTP 200 response containing the updated organization
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeStatus(@PathVariable Long id, @RequestBody OrganizationStatusRequest status) {
        return ResponseEntity.ok(organizationService.changeStatus(id, status));
    }

    // Tenant-administrator CRUD operations.

    /**
     * Creates a tenant administrator for an organization.
     *
     * @param organizationId organization identifier
     * @param tanentAdminRequest tenant-administrator details
     * @return an HTTP 201 response containing the organization
     */
    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable Long organizationId, @Valid @RequestBody TanentAdminRequest tanentAdminRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.createTenantAdmin(organizationId, tanentAdminRequest));
    }

    /**
     * Retrieves the tenant administrator assigned to an organization.
     *
     * @param organizationId organization identifier
     * @return an HTTP 200 response containing the tenant-administrator details
     */
    @GetMapping("/{organizationId}/tenant-admin")
    public  ResponseEntity<TenantAdminResponse> findTenantAdmin(@PathVariable Long organizationId) {
        return ResponseEntity.status(HttpStatus.OK).body(organizationService.getTenantAdmin(organizationId));
    }

    /**
     * Updates the tenant administrator assigned to an organization.
     *
     * @param organizationId organization identifier
     * @param tanentAdminRequest updated tenant-administrator details
     * @return an HTTP 200 response containing the updated tenant-administrator details
     */
    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId, @Valid @RequestBody TanentAdminRequest tanentAdminRequest) {
        return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId, tanentAdminRequest));
    }

    /**
     * Deletes the tenant administrator assigned to an organization.
     *
     * @param organizationId organization identifier
     * @return an HTTP 204 response
     */
    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId) {
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }
}
