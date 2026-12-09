# Pathfinder — Student Opportunity Recommendation System

A Spring Boot and Thymeleaf web app that recommends courses, projects, skills, hackathons, and internships from a student's skills and interests. The project includes profile editing, opportunity type filters, feedback buttons, and an admin dashboard.

## Run the Java website

Install Java 17+ and Maven. From this folder run:

```sh
mvn spring-boot:run
```

Then visit http://localhost:8080. No separate database setup is required. Sample opportunities are included in the Java code.

## Open a preview without Java or Maven

Extract the ZIP and double-click `OPEN-PREVIEW.bat`. It opens `preview.html` directly in your browser. The preview interactions work locally, but they do not start the Java backend.

## Pages

- `/` — personalized, filterable recommendations
- `/preferences` — select skills, interests, and opportunity types
- `/admin` — opportunity catalogue counts and recommendation settings

## Recommendation approach

The Java recommender compares the skills attached to each opportunity with the student's selected skills and interests. It ranks items using that content match and an adjustable skill weight. Thumbs up or down adds a small positive or negative learning signal for that opportunity type, so later scores adapt to feedback. This is an explainable, lightweight feedback-driven learning demo, rather than a trained large-scale model.

## Demo limitations

This is a single-user classroom prototype. Profile, settings, and feedback are held in memory and reset when the app restarts. It has no login system or persistent database. Replace sample opportunities with verified current listings before real-world use.

## Team presentation

The 10-slide PowerPoint presentation is in the presentation/ folder. It explains the website, recommendation approach, development process, team roles and demo flow.

