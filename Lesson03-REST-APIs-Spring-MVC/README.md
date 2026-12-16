# Lesson 03 · REST APIs with Spring MVC (blocking, Tomcat)

| File | Purpose |
|---|---|
| `Lesson03-Slides.pptx` | 41-slide deck with speaker notes |
| `Lesson03-Course-Material.pdf` | Classroom notes: REST, controllers, binding, status codes, validation, RFC 9457 problem details, thread-safe storage, RestClient BFF |
| `Lesson03-Lab-Guide.pdf` | Labs 1–4 with code and real curl exchanges |
| `Lesson03-Exercises.pdf` | Exercises 1–6 + ETag challenge (no answers) |
| `Lesson03-Exercise-Solutions.pdf` | Model answers, code, real exchanges |
| `labs/` | lab1–lab3: recharge-service (lab3 = final, port 8084); lab4: mytelvora-bff (port 8090) |
| `solutions/` | Runnable exercise solutions |
| `pom.xml` | Builds and tests everything (10 projects, 283 tests): `mvn clean verify` |

Request bodies for curl are in each project's `http/` folder (`curl.exe ... -d "@http/plan-399.json"`).
Domain: Telvora Communications (fictional), see `../00-Telvora-Domain/Telvora-Domain-Reference.md` (updated for Lesson 03).
