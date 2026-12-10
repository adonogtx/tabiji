# 1. Exception package

Date: 2026-12-09

## Context

The project already had `DomainException`, thrown by domain objects when a
business rule is broken, such as cancelling a reservation that is already
cancelled. TBJ-12 needed a new exception for a different situation: a lookup
that finds nothing, such as an unknown station code during a trip search.

A failed lookup is not a business rule of `Station` or `ScheduledTrip`.
Domain classes never throw it, and the domain must not depend on how data is
looked up.

## Decision

Exceptions are placed by what they represent:

* A broken business rule, thrown by a domain object, stays in `domain`.
* A failure outside the domain rules, such as a resource that was not found,
  goes in `exception`.

`ResourceNotFoundException` is unchecked and lives in `exception`.
`DomainException` stays in `domain`.

## Consequences

* The domain package keeps only business concepts and their rules.
* Error handling can map each exception type to one HTTP status. A missing
  resource becomes 404 without inspecting messages.
* Exceptions now live in two packages. Every new exception must be classified
  first: is it a broken business rule or not?
* An exception for reserving a seat that already has an active reservation is
  a broken business rule, but no domain object can detect it: only the service
  sees the other reservations of the seat. Following the rule above, it lives
  in `exception`, not in `domain`.
