# MyRead — Spring Boot Microservices Demo

A simple microservices demo built with Spring Boot and Eureka service discovery, made for my class project.

---

## Presentation

[View slides on Canva](https://canva.link/394i4otjsxuqj8l)
 
## Screenshots
 
![Client - on 7070 port](client.png)
![Streaming - on 7171, 7172...](streaming.png)
 
## Services

| Service | Port | What it does |
|---|---|---|
| `eureka_server` | 8761 | Service registry |
| `streaming_service` | 7171, 7172... | Serves and streams MP4 videos |
| `client_service` | 7070 | User-facing app, discovers streaming via Eureka |

## Getting started

Starts **in this order:**

1. `eureka_server`
2. `streaming_service`
3. `client_service`

Then open: `http://localhost:7070/myreadapp`


The client looks up `streaming_service` through Eureka and redirects you to the playback page - no hardcoded URLs.

## Key endpoints

- `GET /myreadapp` - client home
- `GET /play?title={title}` - triggers Eureka lookup + redirect
- `GET /movie.html?title={title}` - streaming UI
- `GET /videos/{title}.mp4` - raw video stream

## Built with

- Java 21
- Spring Boot 3.4.5
- Spring Cloud 2024.0.1 (Eureka)
- Thymeleaf