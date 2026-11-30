# Backend Vértice

Adequação de login, cadastro e feed de empresas, com preservação dos campos legados em português.

- [Guia de integração e execução](docs/INTEGRACAO.md)
- [Relatório de QA e limites da validação](docs/RELATORIO_QA.md)
- [Contrato OpenAPI](docs/openapi-integracao.json)
- [Matchmaking com inteligência artificial](docs/IA.md)
- [Simulação de produção](docs/SIMULACAO.md)
- [Popular o deploy com dados de demonstração](deploy/popular/README.md) (`python deploy/popular/popular_tudo.py`)
- [Testes (backend, PostgreSQL real, front e ponta a ponta)](docs/TESTES.md)

Java 21. Aplicação: `mvnw.cmd spring-boot:run`; testes: `mvnw.cmd test` (Linux/macOS: `./mvnw`). Consulte o guia para configurar PostgreSQL e a chave de criptografia antes de iniciar.
