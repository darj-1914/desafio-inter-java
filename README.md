# Task Manager Challenge

Solução full stack para o desafio técnico de gerenciamento de tarefas, com foco em arquitetura evolutiva, boas práticas e execução local simples.

## Stack

- Backend: Java 11 + Spring Boot 2.7
- Frontend: React 18 + TypeScript + Vite
- Banco de dados: PostgreSQL
- Migrations: Flyway
- Observabilidade: Spring Boot Actuator + logs estruturados em JSON
- Execução local: Docker Compose
- CI: GitHub Actions

## Arquitetura

O backend foi organizado em camadas para manter baixo acoplamento e clareza de responsabilidade:

- `api`: controllers, contratos HTTP e tratamento de excecoes
- `application`: casos de uso, DTOs de entrada e orquestracao
- `domain`: modelo de negocio, regras basicas e contratos
- `infrastructure`: persistencia JPA, publicacao de eventos e configuracoes

### Decisoes tecnicas

- Usei `Spring Boot` por ser a stack mais previsivel para uma entrega completa em janela curta, mantendo alta legibilidade e baixo atrito operacional.
- Mantive o backend compativel com `Java 11`, porque este ambiente local ja possui essa versao instalada. A solucao segue aderente ao requisito `Java 11+`.
- Implementei o fluxo event-driven com `ApplicationEventPublisher` + listener assincromo. Isso demonstra desacoplamento entre caso de uso e processamento do evento sem depender de infraestrutura externa para a avaliacao local.
- O frontend foi mantido enxuto, mas com visual e UX acima do minimo exigido para reforcar qualidade de entrega e integracao real.
- Como o `Node` local deste ambiente esta defasado, a estrategia principal de execucao do frontend e via `Docker`, garantindo reproducibilidade.

## Event-Driven

Ao criar, atualizar ou remover uma tarefa, a camada de aplicacao publica um `TaskChangedEvent`. Esse evento e consumido de forma assincroma por um handler de auditoria, que registra a ocorrencia em log estruturado.

Esse desenho permite:

- desacoplar o caso de uso do processamento posterior
- substituir facilmente o mecanismo atual por Kafka, RabbitMQ ou outro broker
- evoluir para notificacoes, auditoria persistida ou integracoes externas sem contaminar controllers ou dominio

## Funcionalidades

- Criar tarefa
- Listar tarefas
- Atualizar tarefa
- Remover tarefa
- Healthcheck em `/actuator/health`
- Logs estruturados em JSON
- Teste automatizado do fluxo principal

## Como executar

### Opcao recomendada: Docker Compose

Na raiz do projeto:

```bash
docker compose up --build
```

Apos subir:

- Frontend: [http://localhost:3000](http://localhost:3000)
- Backend: [http://localhost:8080](http://localhost:8080)
- Healthcheck: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

### Executar backend localmente

Requisitos:

- Java 11+
- Maven 3.9+
- PostgreSQL disponivel em `localhost:5432`

Comandos:

```bash
cd backend
mvn spring-boot:run
```

Variaveis suportadas:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SERVER_PORT`

### Executar frontend localmente

O frontend foi preparado para rodar localmente com `Node 20+`, mas a execucao recomendada continua sendo por Docker.

```bash
cd frontend
npm install
npm run dev
```

## Testes

Backend:

```bash
cd backend
mvn clean verify
```

Frontend:

```bash
cd frontend
npm install
npm run build
```

## Endpoints

### Tarefas

- `POST /api/tasks`
- `GET /api/tasks`
- `PUT /api/tasks/{id}`
- `DELETE /api/tasks/{id}`

### Exemplo de criacao

```json
{
  "title": "Preparar entrega",
  "description": "Finalizar README e validar containers"
}
```

### Exemplo de atualizacao

```json
{
  "title": "Preparar entrega final",
  "description": "Ajustar documentacao e pipeline",
  "status": "IN_PROGRESS"
}
```

## Estrutura do repositorio

```text
.
|-- backend
|-- frontend
|-- docker-compose.yml
`-- .github/workflows/ci.yml
```

## Uso de IA

Foi utilizada IA para acelerar:

- estruturacao inicial do projeto
- geracao assistida de codigo boilerplate
- revisao de consistencia arquitetural
- apoio na producao da documentacao

Todo o codigo gerado foi revisado, adaptado e validado manualmente.

## Possiveis evolucoes

- adicionar paginacao e filtros na listagem
- incluir OpenAPI/Swagger
- substituir eventos locais por broker real com outbox
- adicionar autenticacao e observabilidade distribuida
- ampliar cobertura de testes com cenarios de erro e integracao de frontend
