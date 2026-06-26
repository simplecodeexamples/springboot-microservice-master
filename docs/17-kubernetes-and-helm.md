# Kubernetes and Helm

## Implemented files

The repository now includes actual Kubernetes manifests under `k8s/` and Helm charts under `helm/`.

Plain manifests:
- [namespace.yaml](file:///d:/Study/springboot-microservice-master/k8s/namespace.yaml)
- [shared-config.yaml](file:///d:/Study/springboot-microservice-master/k8s/shared-config.yaml)
- [secrets.yaml](file:///d:/Study/springboot-microservice-master/k8s/secrets.yaml)
- infrastructure manifests for MySQL, ZooKeeper, Kafka, and RabbitMQ
- service manifests for discovery, config, gateway, account, transaction, notification, and identity services
- [ingress-nginx.yaml](file:///d:/Study/springboot-microservice-master/k8s/ingress-nginx.yaml)

Helm charts:
- [api-gateway Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/api-gateway/Chart.yaml)
- [account-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/account-service/Chart.yaml)
- [transaction-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/transaction-service/Chart.yaml)
- [notification-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/notification-service/Chart.yaml)
- [identity-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/identity-service/Chart.yaml)
- [config-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/config-service/Chart.yaml)
- [discovery-service Chart.yaml](file:///d:/Study/springboot-microservice-master/helm/discovery-service/Chart.yaml)

## Current scope

What is implemented in this phase:
- namespace and shared cluster configuration
- local-dev infrastructure manifests for database and messaging
- one Deployment and Service manifest per Spring service
- ingress-nginx compatible ingress routing to `api-gateway`
- Helm packaging for the seven Spring application services
- shared secret wiring for JWT validation and trusted gateway-to-service auth header propagation

What is still not implemented:
- Helm charts for infrastructure components
- HPA, ConfigMap/Secret templating per chart, and richer production hardening
- Istio, mTLS, and advanced ingress annotations

## Local commands

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/shared-config.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/mysql.yaml
kubectl apply -f k8s/zookeeper.yaml
kubectl apply -f k8s/kafka.yaml
kubectl apply -f k8s/rabbitmq.yaml
kubectl apply -f k8s/discovery-service.yaml
kubectl apply -f k8s/config-service.yaml
kubectl apply -f k8s/account-service.yaml
kubectl apply -f k8s/transaction-service.yaml
kubectl apply -f k8s/notification-service.yaml
kubectl apply -f k8s/identity-service.yaml
kubectl apply -f k8s/api-gateway.yaml
kubectl apply -f k8s/ingress-nginx.yaml
```

Example Helm usage:

```bash
helm install gateway ./helm/api-gateway -n banking
helm install account ./helm/account-service -n banking
```

## Architecture note

This repository still keeps Eureka and Spring Cloud Config in the application architecture while also adding Kubernetes Services and ingress at the platform layer.
