package in.hellomohit.gatekeeper.gateway.Controller;

import in.hellomohit.gatekeeper.gateway.DTO.requestDto.LoginRequest;
import in.hellomohit.gatekeeper.gateway.DTO.responseDto.LoginResponse;
import in.hellomohit.gatekeeper.gateway.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles public authentication requests for the API management service.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /**
     * Creates an authentication controller with the authentication service dependency.
     *
     * @param authenticationService service used to validate credentials and issue login responses
     */
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Authenticates a management user and returns a bearer token.
     *
     * @param request credentials and login details supplied by the caller
     * @return an HTTP 200 response containing the login result
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }
}
