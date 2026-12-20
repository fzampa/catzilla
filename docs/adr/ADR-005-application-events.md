# ADR-005: Application events for work that must wait for a commit

- **Status:** Accepted
- **Date:** 2026-12-20

## Context

Some work must happen only if the data behind it was actually saved. The first case is the email verification link: sign-up saves the user and a token, and the link must reach the person only if that transaction commits. If the link were sent inside the transaction and the transaction then rolled back (for example on a duplicate email), the person would get a link to an account that doesn't exist.

More cases are coming from the [product vision](../product-vision.md): notifications to Home members (a missed feeding, a sitter's visit), invitation emails, and later push notifications. Each is a side effect outside the database that should follow a committed change.

Calling the side effect at the end of a `@Transactional` method doesn't solve this: the method body ends **before** the commit, so the call still happens inside the transaction.

Spring offers application events for this: a service publishes an event, and a listener annotated with `@TransactionalEventListener` runs only after the transaction commits. We need one rule for when to use them and how, because their failure modes aren't obvious.

## Decision

### 1. Use an event when work outside the database must follow a commit

Publish an event with `ApplicationEventPublisher.publishEvent(...)` and handle it in a `@TransactionalEventListener` (default phase `AFTER_COMMIT`) when **all** of these hold:

- The work has an effect outside this transaction: an email, a push notification, a call to another system, a log line meant for a person.
- It must happen only if the transaction commits.
- The request doesn't need its result, and its failure must not undo or fail the request.

Typical uses: sending verification links, invitations and notifications.

### 2. Don't use events for the main flow

Call the other service directly when:

- The caller needs the result, or must fail if the work fails.
- The work changes data that has to be saved in the same transaction (for example creating the verification token, or a membership together with its Home).
- It's a business rule of the request itself. Events hide the flow from someone reading the service; use them for side effects, not as a way to structure logic.

Plain `@EventListener` (runs immediately, inside the transaction) isn't used for now: a direct call does the same and is easier to follow.

Events may also connect two feature packages where a direct call would create a dependency cycle (which `ArchitectureTest` forbids). That is a valid reason too, but only for work that meets the rules above.

### 3. How it works, and what follows from it

These follow from how Spring runs transactional listeners (checked against spring-tx 7.1):

- **Same thread, after the commit, before the response.** The listener runs on the request's thread once the transaction is committed, so its time is added to the request. Slow listeners need the change in section 5.
- **A failing listener doesn't fail the request.** Spring calls `AFTER_COMMIT` listeners from its after-completion callback, which catches the exception and only logs it at ERROR ("TransactionSynchronization.afterCompletion threw exception"). The client gets a success response, and the data stays committed. So a listener can't report failure to the user; the feature needs another way to recover (for verification links: requesting a new one).
- **No transaction, no listener.** If the event is published while no transaction is active, the listener is skipped without an error. Publish only from `@Transactional` service methods. Don't set `fallbackExecution = true` to work around it.
- **The listener's own writes need their own transaction.** The original transaction is finished, so a listener that writes to the database must be `@Transactional(propagation = REQUIRES_NEW)`. Spring allows only `REQUIRES_NEW` or `NOT_SUPPORTED` on a transactional listener and fails at startup otherwise.
- **Not durable.** The event exists only in memory. If the API stops between the commit and the listener (a restart or crash), the work never happens and isn't retried. This is acceptable when the user can trigger the work again. Work that must never be lost needs the outbox described in section 6.

### 4. Conventions

- **Events are records named in the past tense** for what happened: `VerificationLinkCreated`, `MemberInvited`.
- **Events carry the values the listener needs, not entities.** After the commit, entities are detached (and `open-in-view` is off), so reading a lazy relation in a listener fails. Pass IDs and plain values.
- **Events are package-private** unless a listener in another feature package needs them. A public event becomes part of its package's API.
- **Publish from the service layer**, inside the `@Transactional` method that makes the change. Not from controllers, entities or repositories.
- **Listener methods are named for what they do** (`sendAfterCommit`), live in the feature that does the work, and catch and log what they can handle themselves.
- **Test after-commit behaviour with an integration test** against the real database. Replace the outgoing dependency with `@MockitoBean`, check that it's called after a successful request, and check that it's **not** called when the transaction rolls back. `EmailVerificationApiIntegrationTest` shows both.

The first use follows this pattern: `EmailVerificationService.createLinkFor` saves the token and publishes `VerificationLinkCreated`. Its `sendAfterCommit` listener passes the link to `VerificationLinkSender`, which logs it for now.

### 5. Slow work moves off the request thread

A listener that waits on the network (an SMTP server, a push service) will run asynchronously (`@Async` on a bounded executor), so the request doesn't wait for it. This isn't needed yet: the only listener writes a log line. It will be decided together with the first real email sender, including the executor size and what happens to queued work on shutdown.

### 6. Must-not-lose work goes through an outbox

When losing a side effect isn't acceptable (for example a notification a Home relies on), the work will be written to an outbox table in the same transaction and sent by a background job that retries. That will get its own ADR when the first such case appears.

## Rationale

- **Correct by default.** The listener can't run for data that was rolled back, which is the bug this prevents.
- **Built into Spring.** No new dependency, library or infrastructure; the publisher and listener are plain beans and easy to test.
- **Small for the current need.** One event and one listener today. Async execution and an outbox are added only when a listener needs them, with the rule for when already written down.

## Consequences

- Side effects that follow a commit go through an event and a `@TransactionalEventListener`; reviewers can check new code against sections 1, 2 and 4.
- A listener's failure is only visible in the log. Features that use events need a way for the user or the system to recover, and the log must be watched for those errors.
- Side effects can be lost if the API stops at the wrong moment. Acceptable for verification links (a new link can be requested once that endpoint exists); not acceptable for future must-not-lose cases, which go through an outbox (section 6).
- Each listener adds its time to the request until async execution is introduced (section 5).

## Alternatives considered

### Call the side effect directly at the end of the service method

Simplest, but the method ends before the commit, so the side effect runs even when the transaction then rolls back. Rejected.

### `TransactionSynchronizationManager.registerSynchronization` in the service

Gives the same after-commit timing without events, but mixes transaction plumbing into business code and is harder to test and reuse. Rejected in favour of the declarative listener.

### Transactional outbox from the start

Durable and retryable, but needs a table, a polling job and retry rules for a single log line today. Deferred until a must-not-lose case exists (section 6).

### A message broker (RabbitMQ, Kafka)

Durable and scalable, but adds a service to run on the home server for one in-process side effect. Rejected while the API is a single instance.

## Revisit this decision if

- The API runs as more than one instance, or work must survive restarts: introduce the outbox.
- Listener failures go unnoticed in practice: add retries or alerting.
- Events start being used for the main flow, or chains of events become hard to follow.
