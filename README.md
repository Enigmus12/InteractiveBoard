# InteractiveBoard — Collaborative Drawing Demo

This project is a simple demo for a collaborative drawing board built as part of a lab exercise. It's intended for learning and testing only, not production use.

## What was requested

The assignment asked to build an interactive board where multiple users can draw together online. Requirements included:

- Each user starts with a different color.
- What a user draws should appear on the boards of all other users.
- Provide a "clear" button that erases the board for everyone.
- Use polling (timed requests) to simulate real-time interaction if WebSockets are not used.
- Keep the implementation simple and easy to run locally.

## What I implemented

I implemented a minimal collaborative drawing demo using:

- Backend: Spring Boot (Java)
  - Endpoints:
    - `GET /assignColor` — assign or return a color for the user's session.
    - `POST /stroke` — append a small stroke (point) to the shared board.
    - `GET /board` — return all strokes currently on the board.
    - `POST /clear` — clear the board for all users.
  - Session handling is used to give each browser a unique color.
  - The server stores strokes in an in-memory, synchronized list (suitable for demo).

- Frontend: static HTML + p5.js
  - `index.html` includes a p5.js canvas, a "clear" button and a span that shows the user's color.
  - `js/sketch.js` handles canvas drawing and client-side logic:
    - Requests `/assignColor` on load to receive a unique color.
    - Sends strokes to the server when the user drags or clicks (POST `/stroke`).
    - Polls `/board` every 500 ms and redraws the full board so all users see the same content.
    - "Clear" button calls `/clear` to erase the board on the server.

## Project structure (important files)

- `src/main/java/eci/edu/co/WebSiteController.java` — Spring Boot controller with endpoints and session logic.
- `src/main/resources/static/index.html` — front page with p5.js canvas and controls.
- `src/main/resources/static/js/sketch.js` — client logic for drawing/polling.

## How to run locally

1. Build and run the Spring Boot app (from project root):

```powershell
mvn spring-boot:run
```

2. Open one or more browser tabs on:

```
http://localhost:8080/index.html
```


