package in.hellomohit.gatekeeper.gateway.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Checks the database dependency used by the health endpoint.
 */
@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Executes a simple database query and reports whether the database is reachable.
     *
     * @return {@code "UP"} when the database responds correctly, otherwise {@code "DOWN"}
     */
    public String getHealth() {
        String databaseStatus = "DOWN";

        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);

            if(Integer.valueOf(1).equals(result)) {
                databaseStatus = "UP";
            }
        }
        catch(Exception e) {
            System.out.println("MySQL Health check failed " + e.getMessage());
        }
        return databaseStatus;
    }
}
