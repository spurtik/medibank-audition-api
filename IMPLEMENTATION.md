## Code Quality

- Enabled Checkstyle (10.9.3) and PMD (6.45.0).
- Configured them to use existing rule files in `/config`.
- Fixed all violations so `./gradlew check` passes cleanly.
- Reports available under `build/reports/checkstyle` and `build/reports/pmd`.
-

## application.yml renamed to application.yaml

The project originally used application.yml, but due to
formatting inconsistencies in the provided file, the configuration was
standardised to application.yaml,
which is fully supported by Spring Boot and avoids parsing issues.

## Implementation Details

API Endpoint Implementation
The following endpoints were implemented to complete all TODO items related to retrieving posts and comments from the
external JSONPlaceholder API. Each endpoint mirrors the structure of the external service and returns data in a clean,
predictable format.

- GET /posts — Retrieve All Posts
  Purpose: Return all posts from the external API, with optional filtering by userId.

Implementation Notes:

The integration client retrieves all posts using RestTemplate.

The service layer applies optional filtering when userId is provided.

The controller exposes /posts with an optional userId query parameter.

- GET /posts/{id} — Retrieve a Single Post
  Purpose: Return a single post by its ID.

External API: GET https://jsonplaceholder.typicode.com/posts/{id}

Implementation Notes:

Input validation ensures the ID is numeric.

404 responses from the external API are converted into a custom SystemException.

The controller returns the post directly to the client.

- GET /posts/comments?postId={postId} — Comments via Query Parameter
  Purpose: Return all comments belonging to a post using the query parameter pattern.

External API: GET https://jsonplaceholder.typicode.com/comments?postId={postId}

Implementation Notes:

Returns a List<AuditionComment>.

Matches JSONPlaceholder’s structure exactly.

Useful when consumers prefer query‑based filtering.

- GET /posts/{postId}/comments — Comments via Nested Resource
  Purpose: Return all comments for a post using the nested resource pattern.

External API: GET https://jsonplaceholder.typicode.com/posts/{postId}/comments

Implementation Notes:

Also returns a List<AuditionComment>.

Mirrors JSONPlaceholder’s nested URL structure.

Completes the TODO requiring comments “as part of the post” — meaning comments that belong to that post, not embedded
inside a post object.

### Design Considerations

- Consistency With External API
- All endpoints return data in the same structure as JSONPlaceholder.

- Service Layer contains filtering and delegation logic.

- Controller Layer exposes clean REST endpoints and performs validation.

### Error Handling

- External API errors are wrapped in SystemException.

- Invalid input (e.g., non‑numeric IDs) is rejected early.

- Null responses are handled safely using empty lists.

- Null Safety.
  All external responses are treated as nullable. Safe defaults (Collections.emptyList()) prevent runtime failures.