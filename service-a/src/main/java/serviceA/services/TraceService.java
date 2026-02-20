package serviceA.services;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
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
    private final String serviceBUrl;

    public TraceService(RestTemplate restTemplate, @Value("${service-b.url}") String serviceBUrl) {
        this.restTemplate = restTemplate;
        this.serviceBUrl = serviceBUrl;
    }

    public Map<String, Object> trace() {
        String url = serviceBUrl + "/api/b";
        HttpHeaders headers = new HttpHeaders();
        SpanContext ctx = Span.current().getSpanContext();
        headers.set("traceparent", "00-" + ctx.getTraceId() + "-" + ctx.getSpanId() + "-01");
        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
        return response.getBody();
    }
}
