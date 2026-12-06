package in.hellomohit.gatekeeper.gateway.DTO.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
public class HealthResponse {
    private String serviceStatus;
    private String dbStatus;
    private LocalDateTime serviceTimestamp;
}
