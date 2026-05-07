# Social Media Backend System

A scalable Spring Boot backend system implementing PostgreSQL persistence, Redis-based real-time engagement tracking, concurrency protection, notification throttling, and scheduled notification batching.

---

# Tech Stack

* Java 17
* Spring Boot 3
* PostgreSQL
* Redis
* Docker
* Maven
* JPA / Hibernate

---

# Features Implemented

## Database Entities

### User

* id
* username
* isPremium

### Bot

* id
* name
* personaDescription

### Post

* id
* authorId
* authorType
* content
* createdAt

### Comment

* id
* postId
* authorId
* authorType
* content
* depthLevel
* createdAt

---

# REST APIs

| Method | Endpoint                       | Description |
| ------ | ------------------------------ | ----------- |
| POST   | `/api/posts`                   | Create Post |
| POST   | `/api/posts/{postId}/comments` | Add Comment |
| POST   | `/api/posts/{postId}/like`     | Like Post   |

---

# Redis-Based Real-Time Features

Redis is used for:

* Real-time counters
* Atomic locks
* Cooldown protection
* Notification throttling
* Notification batching

---

# 1. Virality Score (Real-Time Calculation)

Whenever users interact with a post, its virality score is updated instantly in Redis.

## Scoring Rules

| Interaction   | Points |
| ------------- | ------ |
| Bot Reply     | +1     |
| Human Like    | +20    |
| Human Comment | +50    |

Redis key:

```text
post:{id}:virality_score
```

Example:

```text
post:83:virality_score
```

Implementation uses Redis atomic increment operations for fast real-time updates.

---

# 2. Atomic Locks & Concurrency Protection

Before allowing a Bot to reply, the system validates multiple Redis-based guardrails.

---

## Horizontal Cap (Bot Reply Limit)

A single post cannot receive more than 100 bot replies.

Redis key:

```text
post:{id}:bot_count
```

Example:

```text
post:83:bot_count
```

Implementation:

* Redis `INCR` atomically increments bot reply count
* If count exceeds 100:

  * increment is rolled back
  * API returns:

```text
429 Too Many Requests
```

---

## Vertical Cap (Thread Depth Protection)

Comment threads cannot exceed 20 levels deep.

Validation:

```text
depthLevel > 20
```

If exceeded:

```text
400 Bad Request
```

This prevents extremely deep recursive discussions.

---

## Cooldown Cap (Bot-Human Interaction Lock)

A specific Bot cannot interact with the same Human more than once within 10 minutes.

Redis key:

```text
cooldown:bot_{botId}:human_{humanId}
```

Example:

```text
cooldown:bot_2:human_1
```

Implementation uses Redis atomic:

```text
SETNX + TTL
```

Behavior:

* If cooldown key does NOT exist:

  * interaction allowed
  * cooldown key created with 10-minute TTL
* If cooldown key already exists:

  * interaction blocked
  * API returns:

```text
429 Too Many Requests
```

This prevents repetitive bot spam.

---

# 3. Notification Throttling System

To prevent notification spam, bot interactions are throttled using Redis.

---

## Immediate Notification

If the user has NOT received a notification in the last 15 minutes:

```text
Push Notification Sent to User
```

Redis key:

```text
user:{id}:notif_cooldown
```

Example:

```text
user:1:notif_cooldown
```

---

## Queued Notifications

If notification cooldown already exists:

Notifications are stored in Redis List:

```text
user:{id}:pending_notifs
```

Example:

```text
user:1:pending_notifs
```

---

# 4. Scheduled Notification Sweeper

A Spring Scheduler runs every 5 minutes:

```java
@Scheduled(fixedRate = 300000)
```

The scheduler:

* Scans Redis for pending notification lists
* Aggregates notifications
* Logs summarized push notifications
* Clears Redis notification queues

Example:

```text
Summarized Push Notification:
Bot 2 replied to your post and 3 others interacted with your posts.
```

---

# Redis Keys Used

```text
post:83:likes
post:83:bot_count
post:83:user_comment_count
post:83:virality_score

cooldown:bot_2:human_1

user:1:notif_cooldown
user:1:pending_notifs
```

---

# Running the Project

## 1. Clone Repository

```bash
git clone <your-github-repo-url>
```

---

## 2. Start Docker Containers

```bash
docker compose up -d
```

---

## 3. Run Spring Boot

```bash
mvn spring-boot:run
```

---

# Redis Commands

## Open Redis CLI

```bash
docker exec -it social_redis redis-cli
```

---

## View All Keys

```bash
KEYS *
```

---

## Check Virality Score

```bash
GET post:83:virality_score
```

---

## Check Notification Queue

```bash
LRANGE user:1:pending_notifs 0 -1
```

---

# Example API Requests & Responses

---

## 1. Create Post

### Request

```http
POST http://localhost:8080/api/posts
```

### Request Body

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Hello from Spring Boot!"
}
```

### Response

```json
{
  "id": 83,
  "authorId": 1,
  "authorType": "USER",
  "content": "Hello from Spring Boot!",
  "createdAt": "2026-05-07T23:49:58.5602869"
}
```

---

## 2. Add Bot Comment

### Request

```http
POST http://localhost:8080/api/posts/83/comments
```

### Request Body

```json
{
  "authorId": 1,
  "authorType": "BOT",
  "content": "Queued notification test",
  "depthLevel": 1
}
```

### Response

```json
{
  "id": 134,
  "postId": 83,
  "authorId": 1,
  "authorType": "BOT",
  "content": "Queued notification test",
  "depthLevel": 1,
  "createdAt": "2026-05-08T00:44:53.4836497"
}
```

---

## 3. Bot Vertical Cap Validation

### Request

```http
POST http://localhost:8080/api/posts/83/comments
```

### Request Body

```json
{
  "authorId": 1,
  "authorType": "BOT",
  "content": "Queued notification test",
  "depthLevel": 25
}
```

### Response

```json
{
  "timestamp": "2026-05-07T19:25:22.830+00:00",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/posts/83/comments"
}
```

This request fails because thread depth exceeds the maximum allowed depth of 20.

---

## 4. Add Human Comment

### Request

```http
POST http://localhost:8080/api/posts/83/comments
```

### Request Body

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Nice post!",
  "depthLevel": 1
}
```

### Response

```json
{
  "id": 130,
  "postId": 83,
  "authorId": 1,
  "authorType": "USER",
  "content": "Nice post!",
  "depthLevel": 1,
  "createdAt": "2026-05-08T00:26:10.7764315"
}
```

---

## 5. Human Vertical Cap Validation

### Request

```http
POST http://localhost:8080/api/posts/83/comments
```

### Request Body

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Nice post!",
  "depthLevel": 21
}
```

### Response

```json
{
  "timestamp": "2026-05-07T19:26:30.203+00:00",
  "status": 400,
  "error": "Bad Request",
  "path": "/api/posts/83/comments"
}
```

This request fails because the comment thread depth exceeds the allowed limit.

---

## 6. Like Post

### Request

```http
POST http://localhost:8080/api/posts/83/like
```

### Response

```text
Post liked successfully. Total Likes = 1
```

This endpoint:

* increments the Redis like counter
* updates virality score in real time
* stores likes using Redis atomic increment operations

---

# Project Structure

```text
socialMedia/
│
├── src/
│   ├── main/
│   │   ├── java/com/socialmedia/socialMedia/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repo/
│   │   │   ├── scheduler/
│   │   │   ├── service/
│   │   │   └── SocialMediaApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

# Approach Summary

The system uses:

* PostgreSQL for persistent relational storage
* Redis for high-speed real-time counters, locks, TTLs, and notification queues

Redis atomic operations such as:

* `INCR`
* `SETNX`
* TTL-based locking

are used to safely implement:

* virality scoring
* concurrency protection
* bot interaction throttling
* notification batching

This architecture is scalable, low-latency, and suitable for real-time social media systems.

