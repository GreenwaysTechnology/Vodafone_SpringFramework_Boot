# Lesson 02 · Spring Boot Core Fundamentals (IoC, beans and configuration)

| File | Purpose |
|---|---|
| `Lesson02-Slides.pptx` | 50-slide deck with speaker notes (trainer script per slide) |
| `Lesson02-Course-Material.pdf` | Classroom notes in trainer voice: starters and the BOM, startup sequence, BeanFactory vs ApplicationContext, DI rules, scopes and lifecycle, configuration and profiles, runners; quiz and interview answers |
| `Lesson02-Lab-Guide.pdf` | Labs 1–5 on one continuous project, with code and real console output |
| `Lesson02-Exercises.pdf` | Exercises 1–6 + challenge (no answers) |
| `Lesson02-Exercise-Solutions.pdf` | Model answers, full code, real output |
| `labs/` | The recharge-service project at the end of each lab (lab5-runners-cli is the final state) |
| `solutions/` | Runnable exercise solutions |
| `pom.xml` | Builds and tests everything (11 projects, 177 tests): `mvn clean verify` |

Starting point: `../Lesson01-Spring-Framework-Introduction/solutions/ex6-spring-boot-tuning` (recharge-service on port 8084).

Run the final service:

    cd labs/lab5-runners-cli
    mvn package
    java -jar target/recharge-service-2.0.0.jar                                   # web service on 8084
    java -jar target/recharge-service-2.0.0.jar --spring.profiles.active=dev      # sandbox SMS, Diwali offer on
    java -jar target/recharge-service-2.0.0.jar --spring.profiles.active=batch --job=bulk-recharge --file=samples/bulk-recharges.csv

Domain: Telvora Communications (fictional). See `../00-Telvora-Domain/Telvora-Domain-Reference.md` (updated for Lesson 02).
Versions: Java 21, Spring Framework 7.1.0, Spring Boot 4.2.0.
