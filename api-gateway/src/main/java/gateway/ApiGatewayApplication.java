package gateway;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {

        Resource resource = Resource.create(Attributes.of(
                AttributeKey.stringKey("service.name"), "api-gateway"
        ));

        String otelEndpoint = System.getenv().getOrDefault("OTEL_EXPORTER_OTLP_ENDPOINT", "http://localhost:4317");
        SpanExporter exporter = OtlpGrpcSpanExporter.builder().setEndpoint(otelEndpoint).build();

        SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
                        .setResource(resource)
                                .addSpanProcessor(BatchSpanProcessor.builder(exporter).build())
                                        .build();

        OpenTelemetry openTelemetry = OpenTelemetrySdk.builder()
                        .setTracerProvider(tracerProvider)
                                .buildAndRegisterGlobal();

        openTelemetry.getTracer("api-gateway", "1.0");

        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
