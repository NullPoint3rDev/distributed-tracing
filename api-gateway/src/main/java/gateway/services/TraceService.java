package gateway.services;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class TraceService {

    private final RestTemplate restTemplate;
    private final String serviceAUrl;
    private final Tracer tracer;

    public TraceService(RestTemplate restTemplate, @Value("${service-a.url}") String serviceAUrl, Tracer tracer) {
        this.restTemplate = restTemplate;
        this.serviceAUrl = serviceAUrl;
        this.tracer = tracer;
    }

    public Map<String, Object> trace() {
        Span span = tracer.spanBuilder("gateway.trace").startSpan();
        try (Scope scope = span.makeCurrent()) {
            String url = serviceAUrl + "/api/a";
            HttpHeaders headers = new HttpHeaders();
            SpanContext ctx = Span.current().getSpanContext();
            headers.set("traceparent", "00-" + ctx.getTraceId() + "-" + ctx.getSpanId() + "-01");
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            return response.getBody();
        } finally {
            span.end();
        }
    }
}
