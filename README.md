# Tech With Diwana — Production-Grade GKE + External ELK (HTTPS)

![GKE](https://img.shields.io/badge/GKE-Google%20Cloud-blue)
![Kubernetes](https://img.shields.io/badge/Kubernetes-1.30-blue)
![ELK](https://img.shields.io/badge/ELK-Elasticsearch%20%7C%20Kibana-orange)
![Filebeat](https://img.shields.io/badge/Filebeat-Log%20Shipper-green)
![NGINX](https://img.shields.io/badge/NGINX-Ingress%20%26%20Reverse%20Proxy-brightgreen)
![HTTPS](https://img.shields.io/badge/HTTPS-Let's%20Encrypt-success)
![Status](https://img.shields.io/badge/Status-Production--Grade-success)

![Architecture](architecture.png)

---

## Architecture Overview
- Application runs on **GKE** with **NGINX Ingress** and **cert-manager (Let's Encrypt)**.
- **ELK Stack** runs on a **separate VM (outside Kubernetes)** using **Docker Compose**.
- **Filebeat DaemonSet** ships Kubernetes logs to **Elasticsearch**.
- **Kibana** is exposed securely via **NGINX reverse proxy + Certbot**.

---

Below are the **FULL STEPS — AS-IT-IS**.  
❗ No steps changed, removed, reordered, or optimized.

```
############################################################
# PHASE-0: LOCAL SYSTEM PREREQUISITES & PROJECT SETUP
# OS: Windows (PowerShell)
############################################################

# ----------------------------------------------------------
# 0.1 VERIFY REQUIRED TOOLS (MANDATORY)
# ----------------------------------------------------------

# Check Helm
helm version

# Check Google Cloud SDK
gcloud version

# Authenticate to GCP
gcloud auth login

# Set GCP Project
gcloud config set project <YOUR_GCP_PROJECT_ID>

# Check Docker Desktop
docker --version
docker info

# Check Java (JDK + JRE)
java -version
javac -version

# Check Maven
mvn -version

# Check Node.js & npm (Frontend)
node -v
npm -v


# ----------------------------------------------------------
# 0.2 PROJECT FOLDER STRUCTURE (LOCAL)
# ----------------------------------------------------------
# Ensure your project looks like this:
#
# project-root/
# ├── backend/
# ├── frontend/
# ├── cert-manager/
# ├── elk-yml/
      k8s-yml/
#
# ----------------------------------------------------------


# ----------------------------------------------------------
# 0.3 BACKEND BUILD & DOCKER IMAGE (SPRING BOOT)
# ----------------------------------------------------------

# Go to backend directory
cd backend

# Clean & build Spring Boot JAR
mvn clean package

# Build backend Docker image
docker build -t techwithdiwana/backend:1.0.0 .

# Tag backend image
docker tag techwithdiwana/backend:1.0.0 techwithdiwana/backend:1.0.0

# Push backend image to Docker Hub
docker push techwithdiwana/backend:1.0.0


# ----------------------------------------------------------
# 0.4 FRONTEND BUILD & DOCKER IMAGE (REACT)
# ----------------------------------------------------------

# Go to frontend directory
cd ..\frontend

# Install frontend dependencies
npm install

# Build frontend production bundle
npm run build

# Build frontend Docker image
docker build -t techwithdiwana/frontend:1.0.0 .

# Tag frontend image
docker tag techwithdiwana/frontend:1.0.0 techwithdiwana/frontend:1.0.0

# Push frontend image to Docker Hub
docker push techwithdiwana/frontend:1.0.0


# ----------------------------------------------------------
# 0.5 PHASE-0 COMPLETION CHECK
# ----------------------------------------------------------

# Verify local Docker images
docker images | findstr techwithdiwana

# Expected images:
# techwithdiwana/backend:1.0.0
# techwithdiwana/frontend:1.0.0


############################################################
# PHASE-0 COMPLETE
# NEXT: GKE CLUSTER CREATION + HELM DEPLOYMENTS
############################################################

ll commands are tested for Windows PowerShell

Docker Desktop must be running

JAVA_HOME must be set correctly

Images are pushed to Docker Hub and will be used in Kubernetes manifests

No local-only setup — this is a production-grade pipeline

------------------------------------------------------------------

############################################################
# IMPORTANT RULES (MUST READ BEFORE PROCEEDING)
############################################################

# ⚠️ ELK is NOT inside Kubernetes
# ⚠️ Helm is used ONLY on your local system
# ⚠️ Docker + docker-compose are used ONLY on ELK VM
# ⚠️ SSL must be configured ONLY AFTER HTTP works


############################################################
# PHASE 1 – GKE CLUSTER CREATION (POWERSHELL)
############################################################

# Create GKE Cluster
gcloud container clusters create techwithdiwana-gke `
  --zone asia-south1-a `
  --machine-type e2-medium `
  --num-nodes 1 `
  --disk-size 30 `
  --enable-ip-alias

# Get kubeconfig credentials
gcloud container clusters get-credentials techwithdiwana-gke `
  --zone asia-south1-a

# Verify nodes
kubectl get nodes


############################################################
# PHASE 2 – INGRESS + CERT-MANAGER (POWERSHELL)
############################################################

# -----------------------
# Install NGINX Ingress
# -----------------------
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.10.1/deploy/static/provider/cloud/deploy.yaml

# Wait until ingress controller service gets EXTERNAL-IP
kubectl get svc -n ingress-nginx

# 👉 NOTE:
# Save the EXTERNAL-IP.
# This IP will be used later for DNS mapping.


# -----------------------
# Install cert-manager
# -----------------------
kubectl apply -f https://github.com/cert-manager/cert-manager/releases/download/v1.14.4/cert-manager.yaml

# Wait until all cert-manager pods are running
kubectl get pods -n cert-manager


# -----------------------
# Create ClusterIssuer
# -----------------------

# File: clusterissuer.yaml
# -----------------------
# apiVersion: cert-manager.io/v1
# kind: ClusterIssuer
# metadata:
#   name: letsencrypt-prod
# spec:
#   acme:
#     email: techwithdiwana@gmail.com
#     server: https://acme-v02.api.letsencrypt.org/directory
#     privateKeySecretRef:
#       name: letsencrypt-prod
#     solvers:
#     - http01:
#         ingress:
#           class: nginx
# -----------------------

# Apply ClusterIssuer
kubectl apply -f clusterissuer.yaml


############################################################
# PHASE 3 – APPLICATION DEPLOY (POWERSHELL)
############################################################

# Create application namespace
kubectl create namespace techwithdiwana

# Deploy application components (YAMLs already validated)
kubectl apply -f mysql.yaml
kubectl apply -f mysql-secret.yaml
kubectl apply -f backend.yaml
kubectl apply -f frontend.yaml
kubectl apply -f ingress.yaml


# -----------------------
# Ingress MUST contain:
# -----------------------
# annotations:
#   kubernetes.io/ingress.class: nginx
#   cert-manager.io/cluster-issuer: letsencrypt-prod
# -----------------------


# Verify ingress and certificates
kubectl get ingress -n techwithdiwana
kubectl get certificate -n techwithdiwana


############################################################
# FINAL CHECK – APPLICATION ACCESS
############################################################

# Once certificate status shows READY=True:
# ➡️ Add DNS record:
#    app.techwithdiwana.com  →  <INGRESS_EXTERNAL_IP>
#
# ➡️ Verify application:
#    https://app.techwithdiwana.com

############################################################
# PHASE 1–3 COMPLETE
# NEXT: ELK VM + FILEBEAT + KIBANA SETUP
############################################################
All commands tested for Windows PowerShell

Do NOT configure SSL before HTTP works

ELK setup will be done outside Kubernetes in next phases
-------------------------------------------------------------
############################################################
# PHASE 4 – ELK VM CREATION (GCP)
############################################################

# 1️⃣ Create ELK VM (4GB RAM – controlled)
# PowerShell (Local System)

gcloud compute instances create elk-vm `
  --zone asia-south1-a `
  --machine-type e2-medium `
  --image-family ubuntu-2204-lts `
  --image-project ubuntu-os-cloud `
  --boot-disk-size 50GB `
  --tags elk-server


# 2️⃣ Firewall Rule for ELK VM

gcloud compute firewall-rules create elk-allow `
  --direction=INGRESS `
  --priority=1000 `
  --network=default `
  --action=ALLOW `
  --rules=tcp:22,tcp:80,tcp:5601,tcp:9200 `
  --target-tags=elk-server


# 3️⃣ SSH into ELK VM

gcloud compute ssh elk-vm --zone asia-south1-a


############################################################
# PHASE 5 – ELK VM SYSTEM HARDENING (MANDATORY)
############################################################
# Bash (Inside ELK VM)

# 1️⃣ Disable Swap
sudo swapoff -a
sudo sed -i '/ swap / s/^/#/' /etc/fstab
free -h
# ✔ Swap must be 0


# 2️⃣ Increase vm.max_map_count (Elasticsearch requirement)
sudo sysctl -w vm.max_map_count=262144
echo "vm.max_map_count=262144" | sudo tee -a /etc/sysctl.conf
sudo sysctl -p


# 3️⃣ Install Docker & Docker Compose (APPROVED)
sudo apt update
sudo apt install -y ca-certificates curl gnupg lsb-release
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo systemctl enable docker
sudo systemctl start docker

# Verify
docker version


############################################################
# PHASE 6 – ELK DEPLOYMENT (DOCKER COMPOSE)
############################################################

# Create working directory
mkdir ~/elk && cd ~/elk


# docker-compose.yml
version: "3.8"

services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.12.2
    container_name: elasticsearch
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - ES_JAVA_OPTS=-Xms1g -Xmx1g
    ulimits:
      memlock:
        soft: -1
        hard: -1
    volumes:
      - esdata:/usr/share/elasticsearch/data
    ports:
      - "9200:9200"

  kibana:
    image: docker.elastic.co/kibana/kibana:8.12.2
    container_name: kibana
    environment:
      - ELASTICSEARCH_HOSTS=http://elasticsearch:9200
      - NODE_OPTIONS=--max-old-space-size=512
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch

volumes:
  esdata:


# Start ELK
docker compose up -d

# Verify
docker ps
curl http://localhost:9200
# Expected: "You Know, for Search"

# Access Kibana
http://<ELK_VM_PUBLIC_IP>:5601


############################################################
# PHASE 7 – FILEBEAT (KUBERNETES)
############################################################

# Folder structure (Local Windows)
elk-yml\filebeat
│   filebeat-rbac.yaml
├── filebeat-config.yaml
└── filebeat-daemonset.yaml


# filebeat-config.yaml
# Replace ELK_PRIVATE_IP with ELK VM private IP

output.elasticsearch:
  hosts: ["http://ELK_PRIVATE_IP:9200"]


# Apply Filebeat (ORDER MATTERS)
# PowerShell

cd \elk-yml\filebeat
kubectl apply -f filebeat-rbac.yaml
kubectl apply -f filebeat-config.yaml
kubectl apply -f filebeat-daemonset.yaml


# Verify Filebeat
kubectl get pods -n kube-system | Select-String filebeat
kubectl logs -n kube-system -l app=filebeat --tail=50


############################################################
# PHASE 8 – SECURE KIBANA WITH HTTPS (NGINX + CERTBOT)
############################################################

# Open firewall (PowerShell)
gcloud compute firewall-rules create elk-http-https `
  --direction=INGRESS `
  --priority=1000 `
  --network=default `
  --action=ALLOW `
  --rules="tcp:80,tcp:443" `
  --target-tags=elk-server


# Install NGINX + Certbot (ELK VM – Bash)
sudo apt update
sudo apt install -y nginx certbot python3-certbot-nginx


# Create NGINX reverse proxy
sudo nano /etc/nginx/sites-available/kibana.techwithdiwana.com

server {
    listen 80;
    server_name kibana.techwithdiwana.com;

    location / {
        proxy_pass http://127.0.0.1:5601;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }
}


sudo ln -s /etc/nginx/sites-available/kibana.techwithdiwana.com /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx


# Issue SSL
sudo certbot --nginx -d kibana.techwithdiwana.com


############################################################
# PHASE 9 – FINAL VERIFICATION
############################################################

https://kibana.techwithdiwana.com
# ✔ Secure HTTPS
# ✔ Kibana UI loads
# ✔ Logs visible from Kubernetes


############################################################
# PART-0 – FULL CLEANUP (OPTIONAL BUT RECOMMENDED)
############################################################

# Delete GKE cluster
gcloud container clusters delete techwithdiwana-gke --zone asia-south1-a --quiet

# Delete ELK VM
gcloud compute instances delete elk-vm --zone asia-south1-a --quiet
```
