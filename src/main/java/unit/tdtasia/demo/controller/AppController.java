package unit.tdtasia.demo.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name="API check health",
        description = "Check health of app"
)
@RestController
public class AppController {
    @GetMapping("api/health")
    public String healthCheck() {
        return "Spring boot app is running";
    }
}
