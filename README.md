# sfg-pet-clinic

[![Maven Build](https://github.com/dboeckli/sfg-pet-clinic/actions/workflows/maven-build.yml/badge.svg)](https://github.com/dboeckli/sfg-pet-clinic/actions/workflows/maven-build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_sfg-pet-clinic&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=dboeckli_sfg-pet-clinic)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_sfg-pet-clinic&metric=coverage)](https://sonarcloud.io/summary/new_code?id=dboeckli_sfg-pet-clinic)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_sfg-pet-clinic&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_sfg-pet-clinic)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_sfg-pet-clinic&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_sfg-pet-clinic)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=dboeckli_sfg-pet-clinic&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=dboeckli_sfg-pet-clinic)

## Abstract

This project is a modern implementation of the classic Spring Pet Clinic application, developed using Spring Boot 4 and Java 25. It demonstrates best practices in Java development and cloud-native deployments. The application is built with a modular multi-module architecture, utilizing Spring Data JPA for data persistence, Spring MVC for the web interface, and Lombok for reducing boilerplate code.

Key Features:
- Full Docker container support
- Kubernetes deployment with Helm charts
- Integrated monitoring through Spring Boot Actuator
- Modern web interface using Bootstrap 5
- CI/CD pipeline via GitHub Actions
- Modular structure separating data and web components

## Architecture Overview

```mermaid
graph LR
    Browser(["💻 Browser"])
    Prometheus(["📈 Prometheus"])

    subgraph Web ["sfg-pet-clinic-web"]
        MVC["Spring MVC\nThymeleaf UI\n:8080"]
        Actuator["Spring Boot\nActuator"]
    end

    subgraph Data ["sfg-pet-clinic-data"]
        Service["Service Layer\n(map / spring-data-jpa)"]
        Repo["Spring Data JPA\nRepositories"]
    end

    subgraph Databases ["Database"]
        H2[("H2\nIn-Memory")]
    end

    Browser <-->|"HTTP"| MVC
    MVC --> Service
    Service --> Repo
    Repo <--> H2
    Actuator -->|"scrape\n/actuator/prometheus"| Prometheus
```

## Domain Model

```mermaid
erDiagram
    owner {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR address
        VARCHAR city
        VARCHAR telephone
    }

    pet {
        BIGINT id PK
        VARCHAR name
        DATE    birth_date
        BIGINT  type_id FK
        BIGINT  owner_id FK
    }

    pet_type {
        BIGINT id PK
        VARCHAR name
    }

    visit {
        BIGINT id PK
        DATE    date
        VARCHAR description
        BIGINT  pet_id FK
    }

    vet {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
    }

    speciality {
        BIGINT id PK
        VARCHAR description
    }

    vet_specialities {
        BIGINT vet_id FK
        BIGINT speciality_id FK
    }

    owner ||--o{ pet : "owns"
    pet_type ||--o{ pet : "typed as"
    pet ||--o{ visit : "has"
    vet ||--o{ vet_specialities : "has"
    speciality ||--o{ vet_specialities : "assigned"
```

## Access

GUI: http://localhost:8080/ or http://localhost:30080

Based on: https://github.com/spring-projects/spring-petclinic.git

## Sandbox (local dev environment)

The sandbox is provisioned by the [opencode-sandbox-kit](https://codeberg.org/dboeckli/opencode-sandbox-kit)
and runs as a Docker container (MicroVM). It mounts this repo, starts the agent, and connects the
IntelliJ MCP server.

### Start the sandbox (OpenCode)

```powershell
sbx run docker.io/domboeckli/sbx-opencode:latest `
    --skills=off `
    --static-mcp idea,k8s,docker `
    . `
    "C:\development\maven-repo:ro"
```

## Deployment with Helm

Be aware that we are using a different namespace here (not default).

Go to the directory where the tgz file has been created after 'mvn install'

```powershell
cd sfg-pet-clinic-web/target/helm/repo
```

unpack

```powershell
$file = Get-ChildItem -Filter sfg-pet-clinic-web-chart-*.tgz | Select-Object -First 1
tar -xvf $file.Name
```

install

```powershell
$APPLICATION_NAME = Get-ChildItem -Directory | Where-Object { $_.LastWriteTime -ge $file.LastWriteTime } | Select-Object -ExpandProperty Name
helm upgrade --install $APPLICATION_NAME ./$APPLICATION_NAME --namespace sfg-pet-clinic-web --create-namespace --wait --timeout 5m --debug --render-subchart-notes
```

show logs and show event

```powershell
kubectl get pods -n sfg-pet-clinic-web
```

replace $POD with pods from the command above

```powershell
kubectl logs $POD -n sfg-pet-clinic-web --all-containers
```

Show Details and Event

$POD_NAME can be: sfg-pet-clinic-web

```powershell
kubectl describe pod $POD_NAME -n sfg-pet-clinic-web
```

Show Endpoints

```powershell
kubectl get endpoints -n sfg-pet-clinic-web
```

status

```powershell
helm status $APPLICATION_NAME --namespace sfg-pet-clinic-web
```

test

```powershell
helm test $APPLICATION_NAME --namespace sfg-pet-clinic-web --logs
```

uninstall

```powershell
helm uninstall $APPLICATION_NAME --namespace sfg-pet-clinic-web
```

delete all

```powershell
kubectl delete all --all -n sfg-pet-clinic-web
```

create busybox sidecar

```powershell
kubectl run busybox-test --rm -it --image=busybox:1.36 --namespace=sfg-pet-clinic-web --command -- sh
```

You can use the actuator rest call to verify via port 30080

## Docker

### create image

```shell
.\mvnw clean package spring-boot:build-image
```

or just run

```shell
.\mvnw clean install
```

## Credits

Many thanks to **John Thompson** ([@springframeworkguru](https://github.com/springframeworkguru), [springframework.guru](https://springframework.guru))
for his excellent Spring Framework / Spring Boot courses on Udemy.
