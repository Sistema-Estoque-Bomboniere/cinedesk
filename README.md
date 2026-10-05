# 🎬 CineDesk

Desktop system for managing **customers** and controlling **stock entries** at a movie theater's snack bar (bomboniere).

Academic project for the Systems Development course, built by **DS-Grupo-03**.

## About

CineDesk keeps customer records and snack bar stock entries organized, avoiding duplicate registrations and inconsistent inventory records. It also provides reports to support decision-making.

## Tech Stack

- Java + Swing (GUI)
- MySQL accessed via JDBC
- DAO pattern, three-layer architecture (Presentation, Business, Persistence)
- Maven

## Features

> Check off each item as it gets implemented.

- [ ] Login with encrypted password storage
- [ ] Customer management (create, read, update, delete)
- [ ] Snack bar product stock entries (entries only, no stock output)
- [ ] Customer and snack bar reports
- [ ] Data validation and LGPD compliance

## Project Structure

```
cinedesk/
├── database/                 # SQL scripts
├── docs/                     # documentation and diagrams
└── src/
    ├── main/
    │   ├── java/br/com/cinedesk/
    │   │   ├── dao/          # persistence layer (JDBC)
    │   │   ├── exception/    # custom exceptions
    │   │   ├── model/        # entities
    │   │   ├── service/      # business rules
    │   │   ├── util/         # helpers (connection, validation, etc.)
    │   │   └── view/         # Swing screens
    │   └── resources/        # configuration files
    └── test/java/            # tests
```

## Getting Started

_To be added as the project evolves (database setup, configuration, how to run)._

## Workflow

- Methodology: Scrumban (backlog on Notion)
- Communication: Microsoft Teams
- Version control: GitHub

## Team

| Name | GitHub |
|------|--------|
| Anderson Melo do Nascimento | [@andynnnfw](https://github.com/andynnnfw) |
| Luiz Quadros | [@luizgquadros](https://github.com/luizgquadros) |
| Matheus dos Santos | [@matthew200809](https://github.com/matthew200809) |
| Fabricio | [@DevFcodes](https://github.com/DevFcodes) |
