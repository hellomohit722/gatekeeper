package in.hellomohit.gatekeeper.analytics.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class HealthResponse {
    private String serviceName;
    private String serviceDiscription;
    private String serviceStatus;
}
