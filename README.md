# EclipseStore Demo Projects

This repository contains demo projects that show how to use [EclipseStore](https://eclipsestore.io) as the persistence framework of a backend service. The backend also exposes its object graph to LLM clients over the [Model Context Protocol (MCP)](https://modelcontextprotocol.io).

Each component has its own README with build and run details.

## Components

![Component diagram](docs/component-diagram.png)

| Component | Directory | Tech | Port | Role |
|-----------|-----------|------|------|------|
| Hotel-Backend | [`sb-hotel`](sb-hotel/README.md) | Spring Boot, Spring AI MCP server, EclipseStore | `8080` | Hotel domain (rooms, guests, bookings, payments) persisted with EclipseStore. Exposes a REST API and MCP tools at `/mcp`. |
| MCP-Client (Spring AI) + WebApp frontend | [`eclipsestore-client`](eclipsestore-client/README.md) | Spring Boot, Spring AI MCP client | `8081` | Chat assistant web app. Calls the MCP tools of `sb-hotel` through an LLM (default: Anthropic `claude-haiku-4-5`, OpenAI optional). |
| Frontend (Transformers.js) | [`mcp-browser-client`](mcp-browser-client/README.md) | Node.js ≥ 20, Transformers.js | `3000` | Browser MCP client that runs the language model locally in the browser. No API key needed. |
| MCP-Client (Claude) | n/a | Claude Code / Claude Desktop | n/a | Any MCP-capable Claude client can connect to `http://localhost:8080/mcp`. |

## Quick start

Requirements: JDK 25, Node.js ≥ 20 (only for `mcp-browser-client`).

Run from the repo root. Start the backend first, because the clients need the MCP server:

```bash
(cd sb-hotel && ./gradlew bootRun)
```

Then start one or more clients:

```bash
# Spring AI chat client: http://localhost:8081 (needs ANTHROPIC_API_KEY, or OPENAI_API_KEY with AI_CHAT_PROVIDER=openai)
(cd eclipsestore-client && ./gradlew bootRun)

# Browser client with a local model: http://localhost:3000
(cd mcp-browser-client && npm start)

# Claude Code as MCP client
claude mcp add --transport http sb-hotel http://localhost:8080/mcp
```

`sb-hotel` stores its data in the directory set by `ES_PATH` (default `sb-hotel/es/ittage`).

## Documentation

- [Component diagram](docs/component-diagram.png)
- [Class diagram](docs/class-diagram.drawio.png)
- [Talk outline](docs/TALK-OUTLINE.md): EclipseStore as a vector DB and graph DB replacement
- [`sb-hotel/docs`](sb-hotel/docs): DDD patterns, ports & adapters, hotel object graph

## Class Diagram of Hotel Domain
![](docs/class-diagram.drawio.png)
