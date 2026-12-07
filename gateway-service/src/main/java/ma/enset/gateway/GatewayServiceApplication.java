package ma.enset.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Passerelle réactive (WebFlux).
 * - Routes statiques : /api/beneficiaires/**, /api/virements/**, /api/chat/** (application.yml)
 * - Routes dynamiques via Eureka : http://localhost:8080/BENEFICIAIRE-SERVICE/** (discovery.locator.enabled=true)
 */
@SpringBootApplication
public class GatewayServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }
}
