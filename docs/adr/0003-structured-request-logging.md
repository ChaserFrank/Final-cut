# ADR 0003: Emit structured request logs as JSON


## Context

A remote API needs an audit trail that helps operators trace request failures without exposing internals or collecting sensitive request payloads. Service events already describe business operations; request-level facts should be captured consistently at the HTTP boundary.

## Decision

Use the HTTP logging wrapper to record method, raw path, response status, and elapsed milliseconds for every request. The logger serializes each event as a structured JSON line. Request bodies are never included. Detailed exceptions stay in server-side logs, while clients receive the established error envelope.

## Alternatives considered

- Plain text access lines: readable by humans, but harder to parse reliably.
- Log each request separately in every handler: duplicates code and risks missing routes.
- Include request bodies: offers more debugging context but may capture sensitive data and is not needed for request tracing.

## Consequences

Operators can filter and aggregate request events by fields without parsing custom text. Domain events remain distinct from HTTP access events. Query strings are not part of the logged path, which avoids recording filter values that may contain user-supplied data.

## Implementation status

The HTTP wrapper emits the request fields as structured context, and the database sink stores that context as JSON. The current console and file sinks still render pipe-delimited text, so JSON-lines output in those sinks remains outstanding.
