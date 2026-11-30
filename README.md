# Quiz Microservices (improved)

A public quiz application with three Spring Boot applications:
- **service-registry** – Eureka Server (`8761`)
- **question-service** – question bank and scoring (`8081`)
- **quiz-service** – quiz creation, quiz delivery and result calculation (`8090`)
- **api-gateway** – the only browser entry point and the HTML application (`8765`)

No login or registration is required. The browser UI and REST APIs are served through the API Gateway.

## Requirements
- Java 17+
- PostgreSQL
- Maven (or the included `mvnw` wrapper)

Create two PostgreSQL databases before starting the services:
```sql
CREATE DATABASE questiondb;
CREATE DATABASE quizdb;
```
The default local database credentials in `application.properties` are `postgres` / `ROOT`.
For another setup, set `DB_USERNAME` and `DB_PASSWORD`. You can override the database URLs with
`QUESTION_DB_URL` and `QUIZ_DB_URL`.

## Start order
Open four terminals from the `QuizMicro` directory and run:

```powershell
cd service-registry
.\mvnw.cmd spring-boot:run
```
```powershell
cd question-service
.\mvnw.cmd spring-boot:run
```
```powershell
cd quiz-service
.\mvnw.cmd spring-boot:run
```
```powershell
cd api-gateway
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8765**. The UI includes:
- Take a quiz and submit answers
- Create/list/delete quizzes
- Add one question or bulk-add questions
- List, filter, edit and delete questions
- API Explorer with the full gateway endpoint catalogue

## REST endpoints (call through port 8765)

### Question Service
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/question/allQuestions` | List question bank (correct answers are not serialized) |
| GET | `/question/categories` | List distinct categories |
| GET | `/question/category/{category}` | List questions in a category |
| POST | `/question/addQuestion` | Add a question |
| POST | `/question/addQuestions` | Bulk add questions |
| PUT | `/question/{id}` | Update a question |
| DELETE | `/question/{id}` | Delete a question |
| GET | `/question/generate?categoryName=Java&numQuestions=5` | Generate random question IDs |
| POST | `/question/getQuestions` | Fetch quiz-safe question wrappers |
| POST | `/question/getScore` | Calculate score (service-to-service operation) |

Question JSON example:
```json
{
  "questionTitle": "Which component runs Java bytecode?",
  "option1": "JVM",
  "option2": "JDK",
  "option3": "JRE",
  "option4": "JIT",
  "rightAnswer": "JVM",
  "difficultylevel": "Easy",
  "category": "Java"
}
```

### Quiz Service
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/quiz/create` | Create a quiz |
| GET | `/quiz/all` | List quizzes |
| GET | `/quiz/{id}` | Get quiz metadata |
| GET | `/quiz/get/{id}` | Get quiz questions without answers |
| POST | `/quiz/submit/{id}` | Submit all answers and calculate result |
| DELETE | `/quiz/{id}` | Delete a quiz |

Create quiz body:
```json
{"categoryName":"Java","numQuestions":5,"title":"Java Basics"}
```

Submit body (one response per question ID):
```json
[{"id":1,"response":"JVM"},{"id":2,"response":"Encapsulation"}]
```

## Important notes
- The gateway routes `/question/**` to Question Service and `/quiz/**` to Quiz Service. Open the UI only through port `8765`.
- Correct answers are marked write-only on the Question entity, so public question-list responses do not reveal them. The quiz delivery endpoint returns only question text and options.
- Quiz submission checks that every quiz question is answered exactly once; duplicate, missing or unrelated question IDs are rejected.
- This is a learning/demo application. Because login is intentionally disabled, anyone who can reach the gateway can add, edit and delete questions and quizzes. Do not expose it publicly without adding authorization or restricting network access.
- Question deletion can make an existing quiz unusable if that quiz references the deleted question.
