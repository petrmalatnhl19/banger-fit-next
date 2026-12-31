# F2 adapter design and verified baseline

CI run 51046437291, head 5c37af73c27ac678ae7ed1885d0fe04691804bff, synthetic merge fd1ea47, completed success. Retrieved logs confirm 12/12 host programs including shared owner write admission and concurrent switch. Test uses a simulated owner; not evidence of Android or cross-process safety. The attempting latch precedes lock acquisition, so the non-completion assertion alone is not deterministic proof of contention.

## Next implementation boundary

Use a synchronous transaction-scoped DAO candidate on an IO worker, with the existing exclusive owner acquired and released on the same thread. Do not hold ReentrantLock across suspension, use runBlocking under ownership, or expose Room handles. Dispatch before acquiring ownership. Check authenticated generation inside the same ownership interval as the transaction. Cancellation before admission must not mutate; cancellation after commit must not imply rollback. Define explicit committed/unknown outcomes and idempotent retry policy. Keep recovery and writes on the same stable lock. No production wiring.

Acceptance: deterministic contention handshake, stale and unknown rejection, exceptions and cancellation, transaction rollback, real Room instrumentation, process death and cross-process ownership. F2 remains open. F1 exhaustive writer inventory remains open for production.
