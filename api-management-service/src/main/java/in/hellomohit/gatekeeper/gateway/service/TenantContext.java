package in.hellomohit.gatekeeper.gateway.service;

import in.hellomohit.gatekeeper.gateway.entity.Organization;
import in.hellomohit.gatekeeper.gateway.entity.OrganizationStatus;
import in.hellomohit.gatekeeper.gateway.exception.ApiException;
import in.hellomohit.gatekeeper.gateway.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {

    public OrganizationRepository organizationRepository;

    public TenantContext(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public Organization getOrganization() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)) {
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant identity is missing");
        }

        Long OrganizationId = ((JwtAuthenticationToken)authentication).getToken().getClaim("organization_id");

        if(OrganizationId == null) {
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant identity is missing");
        }

        Organization organization = organizationRepository.findById(OrganizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Organization doesnt exist"));

        if(organization.getStatus() != OrganizationStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Organization is not active");
        }

        return organization;
        }
}
