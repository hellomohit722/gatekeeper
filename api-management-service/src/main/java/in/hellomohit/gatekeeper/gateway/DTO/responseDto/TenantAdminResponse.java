package in.hellomohit.gatekeeper.gateway.DTO.responseDto;

import in.hellomohit.gatekeeper.gateway.entity.ManagementUser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TenantAdminResponse {

    private Long id;
    private Long organizationId;

    private String username;
    private boolean enabled;

    public static TenantAdminResponse from(ManagementUser user) {
        return new TenantAdminResponse(user.getId(), user.getOrganization().getId(), user.getUsername(),
                user.isEnabled());
    }
}
