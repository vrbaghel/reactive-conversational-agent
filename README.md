# Reactive Conversational Agent

## Overview
This project is a reactive, Akka-based conversational agent designed for low-latency AI interactions. It serves as the intelligent interface within the gRPC Inference Gateway, orchestrating communication between local LLMs (via **Ollama**) and cloud-based inference engines over gRPC.

## Core Capabilities
- **Reactive Orchestration**: Built on the **Akka Actor Model** for resilient, non-blocking conversational flows.
- **Hybrid AI Switching**: Seamlessly routes queries between local **Llama 3.2** instances and cloud-based models.
- **gRPC Connectivity**: High-performance, low-latency communication with the **gRPC Inference Gateway**
- **Conversation State Persistence**: Automatically captures and exports conversational context into structured YAML datasets.

## Technical Architecture
This project is designed for containerized cloud-native environments:
1.  **Request Handling**: Exposed via an asynchronous HTTP API.
2.  **Model Selection**: Policy-driven routing between local (Ollama) and remote (gRPC Service) backends.
3.  **Resilience**: Implements timeouts and supervision strategies for reliable long-running AI sessions.

## Configuration & Deployment

### Docker Deployment
1. Build the engine: `docker build -t conversation-client:latest .`
2. Configure `application.conf` with your Ollama and gRPC service endpoints.
3. Run with Docker Compose for local/dev environments.

### API Integration
Send a request to initiate an AI session:
```bash
curl -X POST http://localhost:8080/api/query -d "Your initial prompt"
```
