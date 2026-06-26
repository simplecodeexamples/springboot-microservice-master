# Observability and Actuator

## Actuator

The services expose a focused actuator surface.

Common endpoints:
- `/actuator/health`
- `/actuator/info`
- `/actuator/prometheus`

## Metrics and traces

Local observability uses:
- Prometheus for metrics
- Grafana for dashboards
- Tempo for traces
- OpenTelemetry Collector for OTLP ingestion

Trace export is configured through `management.otlp.tracing.endpoint` in each service `application.yml`.

## Logs

Centralized logs are handled separately through ELK:
- Elasticsearch stores indexed logs
- Logstash ingests application JSON logs
- Kibana is the search UI

## Correlation

The gateway propagates correlation IDs, and trace/span IDs are included in logs so requests can be followed across services.
