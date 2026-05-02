# Job Title Normaliser

A Spring Boot service that normalises free-text job titles into canonical job titles using similarity-based matching.

---

## Tech Stack

- Java 21
- Spring Boot 3.5
- Gradle
- Spring Web
- Spring Validation
- JUnit 5

---

## Build & Run
### Build the application
```bash
./gradlew build
```

### Run the application
```bash
./gradlew bootRun
```

---

## Features
- Normalises messy job titles into canonical forms
- Configurable similarity threshold
- Pluggable matching strategy (JobTitleMatcher)
- Jaccard-based similarity algorithm
- Global exception handling with consistent API error responses

---

## Architecture
```
Client
  │
  ▼
Controller (REST API)
  │
  ▼
Service (orchestration)
  │
  ▼
Matcher (selection logic)
  │
  ▼
Similarity Calculator (Jaccard)
  │
  ▼
Canonical Job Titles
```
- Controller: exposes REST API
- Service: orchestration layer delegating to matcher (no domain logic)
- Matcher: selects the best canonical title
- Similarity Calculator: computes similarity score

---

## Matching algorithm
The default implementation uses a domain-adapted Jaccard similarity:
- Lowercases text
- Removes punctuation and hyphens
- Removes domain-specific stopwords (e.g. seniority levels like "senior", "lead", "principal")
- Tokenises remaining words
- Computes similarity:
```
similarity = intersection / union
```
This ensures:
- "Senior Software Engineer" ≈ "Software Engineer"
- Seniority terms do not dominate matching

---

## API
### Normalise Job Title

**POST** `/api/job-titles/normalise`  
**Content-Type:** `application/json`

### Request
```JSON
{
  "input": "senior software engineer"
}
```

### Success Response (200)
```JSON
{
  "result": "Software Engineer"
}
```

### Error Response (404)
```
{
  "timestamp": "ISO-8601 timestamp",
  "status": 404,
  "error": "Not Found",
  "message": "No matching job title"
}
```

---

## Examples (cURL)

### Normalise a job title

```bash
curl -X POST http://localhost:8080/api/job-titles/normalise \
  -H "Content-Type: application/json" \
  -d '{
    "input": "senior software engineer"
  }'
```

---

## Configuration

### Similarity threshold
Controls how strict matching is:
- Range: 0.0 – 1.0
- Higher = stricter matching

Example:
```
threshold = 0.85;
```

---

## Error Handling

Global exception handler ensures consistent responses:
- IllegalArgumentException → 400 Bad Request
- MethodArgumentNotValidException → 400 Validation Error
- ResponseStatusException → mapped to appropriate HTTP status codes (e.g. 404 Not Found)

All errors return a structured ErrorResponse.

---

## Testing
### Run tests
```bash
./gradlew test
```

### Run integration tests
```bash
./gradlew integrationTest
```

### Run all checks (Unit + Integration)
```bash
./gradlew check
```

---

## Project Structure
```
src/
 ├── main/java/com/example/normaliser
 │    ├── config
 │    ├── controller
 │    ├── domain
 │    ├── dto
 │    ├── exception
 │    ├── matcher
 │    ├── service
 │    └── similarity
 └── test/java
 └── integrationTest/java
```

---

## Design Notes
- Matching is deterministic for a fixed dataset and threshold
- Stopwords intentionally remove seniority bias
- Matcher is pluggable for future algorithms (e.g. embeddings, ML models)
- Service layer currently acts as a delegation boundary (kept to maintain separation between the API layer and domain logic)

## Design Trade-offs
### 1. Rule-based similarity vs ML/embedding models

This project uses a Jaccard similarity approach rather than ML-based embeddings.

Pros:
- Simple, deterministic, and easy to debug
- No training data required
- Fast and lightweight

Cons:
- Limited semantic understanding (e.g. "Engineer" vs "Software Developer")
- Requires manual tuning of stopwords and threshold

This trade-off favours interpretability and simplicity over semantic power.

### 2. Stopword removal strategy

Seniority terms (e.g. senior, lead, principal) are explicitly removed.

Pros:
- Prevents seniority from dominating matching logic
- Improves canonical matching consistency

Cons:
- May lose useful signal in edge cases (e.g. “Lead Designer” vs “Designer”)
- Requires ongoing maintenance as domain evolves

This reflects a domain-biased heuristic rather than a general NLP solution.

### 3. String-based API response vs typed DTOs (internal design)

The API uses a simple response wrapper:
```json
{ 
  "result": "Software Engineer"
}
```

instead of a richer domain-specific DTO.

Pros:
- Minimal and easy to consume
- Reduces over-engineering for a small service

Cons:
- Less extensible if metadata is added later (e.g. confidence, matched input)
- Couples API contract to a simple structure

This prioritises simplicity over extensibility at current scale.

### 4. Service layer as a delegation boundary

The service layer currently delegates directly to the matcher.

Pros:
- Maintains clean layered architecture
- Allows future expansion (caching, logging, orchestration)

Cons:
- Currently, adds minimal functional value
- Could be considered redundant in a smaller codebase

This is a forward-looking architectural decision rather than a necessity today.

### 5. Deterministic matching vs probabilistic ranking

The system always returns the single best match above a threshold.

Pros:
- Predictable and testable behaviour
- Easy to reason about and debug 

Cons:
- No ranked alternatives or confidence distribution
- Hard cut-off via threshold may reject near-matches

This prioritises deterministic behaviour over probabilistic flexibility.

## Future improvements
- synonym dictionary
- confidence scoring
- ranked results
