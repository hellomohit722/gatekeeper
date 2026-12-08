package in.hellomohit.gatekeeper.gateway.DTO.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class OrganizationRequest {
    @NotBlank
    String name;

    @NotBlank
    @Size(min = 3, max = 150)
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
            message = "slug must contain lowercase letters, numbers and single hyphens")
    String slug;
}
