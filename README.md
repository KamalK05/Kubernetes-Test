# kubernetes-test

Short description
- A simple Spring Boot Java project to test Kubernetes deployment locally with Minikube.

## Prerequisites (macOS)
- Java 17\+ (or project Java version)
- Gradle (or use the included Gradle wrapper)
- Docker Desktop (for the Docker driver) or HyperKit
- Homebrew (optional)
- `minikube`
- `kubectl`

Install common tools (example using Homebrew):

    brew update
    brew install minikube kubectl
    # Install Docker Desktop from https://www.docker.com/products/docker-desktop

## Start Minikube
Start Minikube using the Docker driver (recommended if Docker Desktop is installed):

    minikube start --driver=docker

Or use vfkit:

    minikube start --driver=vfkit

Enable Ingress addon (if you will use Ingress):

    minikube addons enable ingress

## Make Docker env available to Minikube
Use the command requested in the project:

    eval $(minikube docker-env)

## Build the application and Docker image
Build the Spring Boot artifact:

    ./gradlew clean build

If your project has a `Dockerfile` at the repo root, build the image (after running one of the `eval` commands above so the image is created in Minikube's Docker daemon):

    docker build -t kubernetes-test:latest .

Verify image present:

    docker images | grep kubernetes-test
    # or inside minikube docker env
    docker images

## Apply Kubernetes manifests
Apply the main k8s manifest:

    kubectl apply -f kubernetes-test-k8s.yaml

Apply the ingress manifest:

    kubectl apply -f kubernetes-test-ingress.yaml

Check resources:

    kubectl get deployments,sts,services,pods -o wide
    kubectl get ingress

Access service locally:
- If Service is NodePort: use `minikube ip` and the node port.
- If Service is ClusterIP and you want local port:

    kubectl port-forward svc/<service-name> 8080:8080

- To open the service via Minikube helper:

    minikube service <service-name>

If using Ingress:
- Add an entry in your `/etc/hosts` mapping the Ingress host to `minikube ip` (use `sudo` and your editor).

    minikube ip
    # then add: <MINIKUBE_IP> <ingress-host-from-yaml>

- Or for local testing, use `curl` with Host header:

    curl -H "Host: example.local" http://$(minikube ip)/path

## Explanation of `kubernetes-test-k8s.yaml`
Typical contents (conceptual):
- `Deployment`
  - Specifies the Spring Boot application container image (e.g., `kubernetes-test:latest`), number of replicas, container port (e.g., 8080), liveness/readiness probes, and environment variables.
- `Service`
  - Exposes the Deployment pods. Could be `ClusterIP` (internal), `NodePort` (host-accessible port), or `LoadBalancer`.
- Optional `ConfigMap` / `Secret`
  - Externalized configuration or secrets used by the application.
- Optional `HorizontalPodAutoscaler`
  - Autoscaling rules for the Deployment.

Important fields to check:
- `spec.template.spec.containers[].image` — ensure matches the image built locally.
- `spec.ports[].containerPort` — should match the Spring Boot server port.
- `service.spec.type` — `ClusterIP`, `NodePort` or `LoadBalancer` depending on access method.

## Explanation of `kubernetes-test-ingress.yaml`
Typical contents (conceptual):
- `Ingress` resource mapping HTTP host/path to the Service created in `kubernetes-test-k8s.yaml`.
- Common fields:
  - `metadata.annotations` — ingress controller-specific annotations (e.g., rewrite rules, SSL redirect).
  - `spec.rules` — host and HTTP paths that forward traffic to a backend service and port.
  - `spec.tls` — optional TLS configuration referencing a secret.

Example behaviour:
- Request to `http://mykubernetestest.com/profile/v1/getProfile` routed to Service `kubernetes-test-service` port 8080.
- If TLS is configured, Ingress will handle HTTPS termination (requires valid cert or local testing with self-signed cert and host mapping).

## Useful commands

    kubectl logs -l app=kubernetes-test
    kubectl describe pod <pod-name>
    kubectl get ingress -o yaml
    minikube dashboard
    minikube tunnel  # if using LoadBalancer services

## Troubleshooting
- If you cannot reach the app, ensure:
  - Pods are `Running` and `Ready`.
  - Service port and container port match.
  - Ingress addon is enabled and ingress controller pods are running.
  - Host entries for Ingress point to `minikube ip`.

## Files
- `kubernetes-test-k8s.yaml` — Deployment, Service (and optional ConfigMap/Secret/HPA).
- `kubernetes-test-ingress.yaml` — Ingress rules mapping host/path to service.

---