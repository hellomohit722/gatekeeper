package in.hellomohit.gatekeeper.gateway.Controller;

import in.hellomohit.gatekeeper.gateway.DTO.responseDto.HealthResponse;
import in.hellomohit.gatekeeper.gateway.service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Exposes the service and database health status.
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    public final HealthService healthService;

    /**
     * Creates a health controller with the database health service dependency.
     *
     * @param healthService service used to check database availability
     */
    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    /**
     * Reports the application and database health status.
     *
     * @return an HTTP 200 response containing the current health information
     */
    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        String dbStatus = healthService.getHealth();
        return ResponseEntity.ok(
                new HealthResponse("UP", dbStatus, LocalDateTime.now()));
    }
}
