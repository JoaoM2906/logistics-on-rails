# Logistics on Rails — Railway Network Management System

> Semester 3 Integrative Project · ISEP (Instituto Superior de Engenharia do Porto) · 2025-26

A full-stack management platform for critical operations in a railway logistics network. Built across 3 Agile SCRUM sprints, integrating a Java backend, Oracle database, TypeScript frontend, and low-level C/Assembly components.

---

## Features

- Railway logistics management — freight, routes, and scheduling across a network
- Full-stack architecture — Java backend + TypeScript/HTML/CSS frontend
- Oracle PL/SQL — stored procedures, triggers, and complex query layer
- Low-level integration — C and x86 Assembly components
- Agile delivery — 3 SCRUM sprints with full planning, reviews, and retrospectives

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java |
| Frontend | TypeScript, JavaScript, HTML5, CSS3 |
| Database | Oracle Database, PL/SQL |
| Systems | C, C++, Assembly (x86) |
| Methodology | Agile SCRUM (3 sprints) |

---

## My Contributions

- **Scrum Master (Sprint 1)** — led sprint planning, standups, and delivery for a 4-person team
- Designed and implemented Oracle PL/SQL stored procedures and triggers
- Built core Java domain model (entities, repositories, application services)
- Integrated low-level C components with the Java application layer

---

## Build & Run

```bash
# Backend
mvn clean install && mvn exec:java

# Database — run scripts in /database/scripts/ against Oracle instance

# C/Assembly components
cd scomp && make
```

---

*Group project — ISEP · Licenciatura em Engenharia Informatica · 2025-26*
*Team: Gabriel Gomes, Joana Braga, Joao Marques, Marcos Menezes*
