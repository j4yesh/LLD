# Rate Limiter — Problem Statement

Design an in-memory rate limiter that allows or rejects requests based on a user's tier and request history.

- Support Token Bucket, Fixed Window, and Sliding Window algorithms.
- Configure each tier with a request limit, time window, and algorithm.
- Keep limits independent per user and handle concurrent requests safely.