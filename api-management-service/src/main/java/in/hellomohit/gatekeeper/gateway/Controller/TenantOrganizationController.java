package in.hellomohit.gatekeeper.gateway.Controller;


import in.hellomohit.gatekeeper.gateway.DTO.requestDto.TanentOrganizationRequest;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.OrganizationResponse;
import in.hellomohit.gatekeeper.gateway.service.OrganizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organizations")
public class TenantOrganizationController {

    OrganizationService organizationService;
    public TenantOrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwnOrganization() {
        return ResponseEntity.ok(organizationService.getOwnOrganization());
    }

    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOrganization(@RequestBody TanentOrganizationRequest tanentOrganizationRequest) {
        return ResponseEntity.ok(organizationService.updateOwnOrganization(tanentOrganizationRequest));
    }
}
