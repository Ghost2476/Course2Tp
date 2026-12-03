# Course2Tp

Android app (Java) where teachers share courses, practical work (TP) and corrections, and students work on the exercises with an AI coach.

## Features
- Two user types: teacher and student, with separate home screens.
- Teachers create subjects with a join code, upload course and TP PDFs, edit the imported exercises, add a corrige and publish corrections.
- Students join a subject with the code, read documents and work on exercises: check an answer, get hints, ask the AI coach.
- AI coach: the app calls an n8n webhook that queries a local Ollama model. It returns a short plan (goal, structure outline, guiding questions) or feedback on the student's answer.
- Photo of a hand-drawn schema, share an answer, and a notification when corrections are published.
- English and French resources, night mode and a tablet layout.

## Technical overview
- Java, Android Studio, Room (SQLite) database accessed through DAOs and repositories (MVC).
- XML views for most screens and one screen built in Java code (About).
- Explicit and implicit intents, notifications, resources with qualifiers (values-fr, values-night, values-sw600dp).

## Project structure
- `app/src/main/java/.../data` : entities, DAOs, repositories
- `app/src/main/java/.../ui` : activities (views and controllers)
- `app/src/main/java/.../importer` : PDF text parsing and answer checking
- `app/src/main/java/.../ai` : client for the AI coach
- `docs/` : project report (PDF)

## Run it
1. Open the project in Android Studio and run it on an emulator or a device.
2. The AI coach is optional. To enable it, set `WEBHOOK_URL` and `APP_KEY` in `ai/AiCoach.java` to your own n8n webhook. Without it the app still works and shows a message suggesting the Hint button.

## Author
Rayen Turki - mobile development mini-project, 2026.
## AI coach workflow (n8n)

![n8n workflow](docs/n8n-workflow.png)

The app sends the exercise to an n8n webhook. n8n calls a local Ollama model and returns the result to the app.

## Screenshots

![Student workspace](docs/app-workspace.png)