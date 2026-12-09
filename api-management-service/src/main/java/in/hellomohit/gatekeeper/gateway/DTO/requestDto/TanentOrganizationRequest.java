package in.hellomohit.gatekeeper.gateway.DTO.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TanentOrganizationRequest {
    @NotBlank
    @Size(min = 3, max = 100)
    private String name;
}
