package serviceA.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import serviceA.services.TraceService;

@RestController
@RequestMapping("/api")
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/a")
    public ResponseEntity<?> trace() {
        return ResponseEntity.ok(traceService.trace());
    }
}
