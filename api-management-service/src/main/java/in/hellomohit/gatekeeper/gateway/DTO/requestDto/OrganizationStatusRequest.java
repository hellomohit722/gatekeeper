package in.hellomohit.gatekeeper.gateway.DTO.requestDto;

import in.hellomohit.gatekeeper.gateway.entity.OrganizationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrganizationStatusRequest {

    @NotNull
    private OrganizationStatus status;
}
