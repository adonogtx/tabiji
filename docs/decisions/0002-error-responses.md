# 2. API error format

Date: 2026-12-22

## Context

Before TBJ-21, the API had no error handling in the web layer. When a
reservation failed because the seat was already reserved, or because the trip
or seat did not exist, the exception escaped the controller and the client
received HTTP 500. These are known conditions, not server failures.

As more endpoints are added, different exceptions will need to be translated
into HTTP responses. Without a shared format, each handler could produce a
different JSON structure, making error handling unpredictable for API
consumers.

## Decision

API errors are returned using Spring's `ProblemDetail`, with exception
handling centralized in a single `@RestControllerAdvice` in
`controller.advice`.

* Each exception type maps to exactly one HTTP status. The handler never
  inspects exception messages to choose a status. This relies on the
  exception classification from decision 1.
* The `detail` field contains the exception message.
* Spring's default values for `type`, `title` and `instance` are kept. The
  default `type` (`about:blank`) is omitted from the JSON, as RFC 9457 allows.
* No custom `type` URI or additional error fields are introduced unless a
  concrete requirement justifies them.

The web layer is responsible for translating application exceptions into
HTTP responses. Services and the exceptions they throw do not depend on HTTP.

## Consequences

* All mapped API errors follow a consistent JSON structure, served as
  `application/problem+json`.
* API consumers can handle errors predictably without depending on
  exception-specific response formats.
* Exception-to-HTTP-status mapping stays centralized, avoiding duplicated
  handling across controllers.
* Future endpoints and exception handlers must follow the same response
  format.
* The `detail` field exposes exception messages, so every message of a mapped
  exception becomes part of the public API. Messages must be written for
  external consumers and never include class names, internal state or stack
  traces.
* Exceptions without a handler still result in HTTP 500. Validation errors
  (400) and `DomainException` are not mapped yet; they will adopt this format
  in the "Predictable errors" item of the roadmap.
* Cancelling a reservation that is already cancelled returns 409, because the
  request conflicts with its current state (TBJ-22). This case has its own
  type, `ReservationAlreadyCancelledException`, which extends
  `DomainException`. Mapping every `DomainException` to 409 would also turn
  invalid input, such as a blank passenger name, into a conflict. Other
  `DomainException` cases remain unmapped.
