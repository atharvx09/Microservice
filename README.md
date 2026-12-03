# Microservices practical

A Java 17 / Spring Boot implementation of the microservices assignment. The Gradle
build contains four independent applications:

| Service | Responsibility | Local port |
|---|---|---:|
| `micro-sender` | Accepts `POST /notification` and publishes the message to RabbitMQ | 8081 |
| `micro-recipient` | Polls RabbitMQ every 5 seconds and returns one buffered message per `GET /message` | 8082 |
| `micro-collector` | Calls the recipient every 25 seconds and saves each received message in PostgreSQL | 8083 |
| `micro-visualizer` | Reads saved messages from PostgreSQL at `GET /saved-messages` | 8084 |

Each application exposes Spring Boot health endpoints and Prometheus metrics at
`/actuator/prometheus`. The collector also exports a randomized
`collector_random_value` gauge.
PostgreSQL creates the shared `saved_messages` schema from
`database/init/01-schema.sql` on initial database setup; both applications
validate that schema rather than racing to create it.

## Run with Docker Compose

Requirements: Docker with the Compose plugin.

```sh
docker compose up --build -d
docker compose ps
```

Send a sample notification and check the persistence endpoint:

```sh
curl -X POST http://localhost:8081/notification \
  -H 'Content-Type: application/json' \
  -d '{"user":"Name LastName","message":"Hello from the sender"}'
curl http://localhost:8084/saved-messages
```

The recipient buffers at most one RabbitMQ item per 5-second poll; the collector
requests at most one buffered item every 25 seconds (5×N). Consequently, wait
for those scheduler intervals before expecting the message to appear in
`/saved-messages`.

RabbitMQ management is at <http://localhost:15672> (`guest` / `guest`).
Prometheus is at <http://localhost:9090>. Grafana is at
<http://localhost:3000> (`admin` / `admin`); the provisioned **Microservices**
dashboard uses the provisioned Prometheus datasource. These demo credentials
must be changed before deployment in a shared or production environment.

## Kubernetes

Build the service images and prepare both stable/canary tags. The two tags point
to the current implementation by default; replace the stable image with a
previous release when performing a real version comparison.

```sh
docker compose build
docker tag micro-recipient:1.0 micro-recipient:2.0
docker tag micro-collector:1.0 micro-collector:2.0
```

Load those images into the selected local cluster, then deploy. For kind:

```sh
kind load docker-image micro-sender:1.0 micro-recipient:1.0 micro-recipient:2.0 \
  micro-collector:1.0 micro-collector:2.0 micro-visualizer:1.0
kubectl apply -f k8s/deployment.yaml
kubectl get deployments,pods,services
kubectl rollout status deployment/micro-collector-stable
kubectl rollout status deployment/micro-collector-canary
kubectl port-forward service/grafana 3000:3000
```

The recipient and collector use stable/canary Deployments selected by common
Services. Their initial 2:1 replica ratio is a simple approximate traffic split;
the collector has three total replicas. Prometheus discovers pods through the
Kubernetes API and scrapes each matching service pod at its pod IP, so each
collector replica is represented as a separate target in the `kubernetes-pods`
job. The Prometheus ServiceAccount is limited to listing/watching pods in the
`default` namespace.

Kubernetes manifests use local image tags (`IfNotPresent`); build/load the
images before applying them. The PostgreSQL manifest requests a 2 GiB PVC and
therefore requires a cluster with a default StorageClass.

## Screenshots and pull request

Once the UI is reachable, capture the Grafana dashboard and Kubernetes rollout
state into `screenshots/` (for example, the Grafana dashboard at
`http://localhost:3000/d/microservices/microservices`, and the output of
`kubectl get deployments,pods -o wide`). The Docker daemon is unavailable in the
authoring environment, and no Kubernetes context is configured, so live UI and
rollout screenshots cannot be generated here.

This directory is not currently a Git repository and has no configured remote.
After placing the project in its target GitHub repository, commit the source and
screenshots and open the requested pull request there.
