package in.hellomohit.gatekeeper.gateway.Controller;

import in.hellomohit.gatekeeper.gateway.DTO.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final String serviceName;
    private final String serviceDiscription;

    public HealthController(@Value("${info.app.name}") String serviceName,
                     @Value("${info.app.discription}")String serviceDiscription) {
        this.serviceName = serviceName;
        this.serviceDiscription = serviceDiscription;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse(serviceName,serviceDiscription,"UP"));
    }
}
