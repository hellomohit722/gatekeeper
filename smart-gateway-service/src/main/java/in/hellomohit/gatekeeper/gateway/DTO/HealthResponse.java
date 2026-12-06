package in.hellomohit.gatekeeper.gateway.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class HealthResponse {
    private String serviceName;
    private String serviceDiscription;
    private String serviceStatus;
}
