package serviceB.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static java.time.Instant.now;

@RestController
@RequestMapping("/api")
public class TraceController {

    @GetMapping("/b")
    public ResponseEntity<?> trace() {
        return ResponseEntity.ok(
                Map.of("service", "service-b", "timestamp", now())
        );
    }
}
