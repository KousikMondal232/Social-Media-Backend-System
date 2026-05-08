# Social Media Engagement Guardrail System

A backend system built using:

* Java 17
* Spring Boot
* PostgreSQL
* Redis
* Docker

This project simulates a social media platform with intelligent engagement guardrails for bot interactions, virality tracking, notification throttling, and Redis-based rate limiting.

---
# 🎥 Demo Video



https://github.com/user-attachments/assets/369f8bc0-f340-42a4-8ec2-ec29ca0e47a4



# Features

## Core Features

* Create Posts
* Add Comments
* Like Posts
* Bot Interactions
* Virality Score Tracking
* Notification Queueing
* Redis Guardrails

---

# Redis-Based Guardrails

## 1. Bot Reply Limit

Limits total bot replies on a post.

```text
Maximum 100 bot replies per post
```

---

## 2. Comment Depth Protection

Prevents excessively deep comment threads.

```text
Maximum depth level = 20
```

---

## 3. Bot Cooldown

Stops the same bot from repeatedly interacting with the same user.

```text
Cooldown = 10 minutes
```

---

## 4. Notification Cooldown

Avoids notification spam.

```text
Cooldown = 15 minutes
```

Notifications are queued and summarized later.

---

# Virality Scoring System

Virality score is stored in Redis and updated whenever interactions happen.

## Scoring Rules

| Interaction Type | Points |
| ---------------- | ------ |
| HUMAN_LIKE       | 20     |
| HUMAN_COMMENT    | 50     |
| BOT_REPLY        | 1      |

---

## Example Virality Calculation

Suppose a post receives:

* 2 Likes
* 1 Human Comment
* 3 Bot Replies

### Calculation

```text
(2 × 20) + (1 × 50) + (3 × 1)
= 40 + 50 + 3
= 93
```

Final virality score:

```text
93
```

---

# Tech Stack

| Technology      | Usage                 |
| --------------- | --------------------- |
| Java 17         | Backend Language      |
| Spring Boot     | REST API Framework    |
| Spring Data JPA | ORM                   |
| PostgreSQL      | Persistent Database   |
| Redis           | Cache & Guardrails    |
| Docker          | Redis Container       |
| Maven           | Dependency Management |
| Lombok          | Boilerplate Reduction |

---

# Project Structure

```text
src/main/java/com/socialmedia/socialMedia

├── config
│   └── RedisConfig.java
│
├── controller
│   └── PostController.java
│
├── dto
│   ├── CreatePostRequest.java
│   └── CreateCommentRequest.java
│
├── entity
│   ├── Post.java
│   ├── Comment.java
│   ├── User.java
│   ├── Bot.java
│   ├── AuthorType.java
│   └── InteractionType.java
│
├── repo
│   ├── PostRepository.java
│   ├── CommentRepository.java
│   ├── UserRepository.java
│   └── BotRepository.java
│
├── service
│   ├── PostService.java
│   ├── GuardrailService.java
│   ├── NotificationService.java
│   ├── NotificationSweeper.java
│   └── ViralityService.java
```

---

# API Endpoints

Base URL:

```text
http://localhost:8080/api/posts
```

---

# 1. Create Post

## Endpoint

```http
POST /api/posts
```

## Request Body

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Hello world"
}
```
<img width="863" height="600" alt="Screenshot 2026-05-08 182625" src="https://github.com/user-attachments/assets/52b6141a-505b-42ba-8a2f-d4978c81235e" />

---

# 2. Add Comment

## Endpoint

```http
POST /api/posts/{postId}/comments
```

## Human Comment Example

```json
{
  "authorId": 2,
  "authorType": "USER",
  "content": "Nice post!",
  "depthLevel": 1
}
```
<img width="835" height="654" alt="Screenshot 2026-05-08 182735" src="https://github.com/user-attachments/assets/d3a13024-c2d2-44e5-a10f-9f845984baef" />

## Bot Comment Example

```json
{
  "authorId": 100,
  "authorType": "BOT",
  "content": "Bot reply",
  "depthLevel": 1
}
```
<img width="803" height="677" alt="image" src="https://github.com/user-attachments/assets/feb10a83-5f33-49d4-a72f-d55bfef41062" />

---

# 3. Like Post

## Endpoint

```http
POST /api/posts/{postId}/like
```
<img width="858" height="491" alt="image" src="https://github.com/user-attachments/assets/7c2e53fc-b0b0-4458-a94d-f056275355f3" />

---

# Running The Project

---

# 1. Clone Repository

```bash
git clone <your-github-repo-url>
```

---

# 2. Create PostgreSQL Database

```sql
CREATE DATABASE socialmedia;
```

---

# 3. Configure application.properties

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/socialmedia
spring.datasource.username=postgres
spring.datasource.password=yourpassword

spring.jpa.hibernate.ddl-auto=update

spring.data.redis.host=localhost
spring.data.redis.port=6379

server.error.include-message=always
```

---

# 4. Start Redis Using Docker

## Pull Redis Image

```bash
docker pull redis
```

---

## Run Redis Container

```bash
docker run -d \
--name social_redis \
-p 6379:6379 \
redis
```

---

## Verify Running Containers

```bash
docker ps
```

---

# 5. Access Redis CLI

```bash
docker exec -it social_redis redis-cli
```

---

# 6. Enable Scheduling

Main class:

```java
@SpringBootApplication
@EnableScheduling
public class SocialMediaApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SocialMediaApplication.class,
                args
        );
    }
}
```

---

# 7. Run Spring Boot Application

```bash
mvn spring-boot:run
```

---

# Testing Using Postman

Use Postman.

Base URL:

```text
http://localhost:8080/api/posts
```

---

# Complete API Testing Flow

---

# Step 1: Create Post

```http
POST http://localhost:8080/api/posts
```

Body:

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Testing project"
}
```

---

# Step 2: Human Comment

```http
POST http://localhost:8080/api/posts/1/comments
```

Body:

```json
{
  "authorId": 2,
  "authorType": "USER",
  "content": "Nice post!",
  "depthLevel": 1
}
```

---

# Step 3: Like Post

```http
POST http://localhost:8080/api/posts/1/like
```

Response:

```text
Post liked successfully. Total Likes = 3
```
<img width="858" height="491" alt="Screenshot 2026-05-08 183647" src="https://github.com/user-attachments/assets/08437f8a-402e-43b2-af3e-42695997c8db" />

---

# Step 4: First Bot Comment

```json
{
  "authorId": 100,
  "authorType": "BOT",
  "content": "Bot 100 replied",
  "depthLevel": 1
}
```

Console:

```text
Push Notification Sent to User 1 : Bot 1 replied to your post
```
<img width="703" height="31" alt="Screenshot 2026-05-08 182959" src="https://github.com/user-attachments/assets/419cc69d-541f-41dd-8726-56cb67e57af2" />


---

# Step 5: Second Bot Comment

Use a different bot id.

```json
{
  "authorId": 101,
  "authorType": "BOT",
  "content": "Bot 101 replied",
  "depthLevel": 1
}
```

Console:

```text
Notification queued for user 1
```
<img width="354" height="29" alt="Screenshot 2026-05-08 183025" src="https://github.com/user-attachments/assets/3a685355-e793-4872-b00c-802bfff38257" />


---

# Step 6: Check Notification Queue

Open Redis CLI:

```bash
docker exec -it social_redis redis-cli
```

Run:

```bash
LRANGE user:1:pending_notifs 0 -1
```

Expected:

```text
1) "Bot 101 replied to your post"
```
<img width="578" height="57" alt="Screenshot 2026-05-08 183056" src="https://github.com/user-attachments/assets/33b03900-2989-4dfa-b4b4-e7909b35624b" />

---

# Step 7: Notification Sweeper

Sweeper runs automatically:

```java
@Scheduled(fixedRate = 300000)
```

Runs every 5 minutes.

For testing:

```java
@Scheduled(fixedRate = 10000)
```

Runs every 10 seconds.

---

# Step 8: Check Summary Notification

Console Output:

```text
Summarized Push Notification: Bot 3 replied to your post and 0 others interacted with your posts.
```
<img width="1044" height="41" alt="image" src="https://github.com/user-attachments/assets/84bd9bce-8b46-4ef9-a049-ac9ab1899870" />


---

# Redis Commands

## Show Keys

```bash
keys *
```

---

## Check Likes

```bash
get post:1:likes
```

---

## Check Virality Score

```bash
get post:1:virality_score
```

---

## Check Bot Count

```bash
get post:1:bot_count
```

---

## Check Pending Notifications

```bash
LRANGE user:1:pending_notifs 0 -1
```

---

## Delete All Redis Data

```bash
FLUSHALL
```

---

# Error Handling

## Depth Limit Error

```json
{
  "status": 400,
  "message": "Comment thread depth cannot exceed 20"
}
```

---

## Bot Cooldown Error

```json
{
  "status": 429,
  "message": "Bot is on cooldown for this human"
}
```

---

## Bot Reply Limit Error

```json
{
  "status": 429,
  "message": "Bot reply limit exceeded for this post"
}
```

---

# Example Virality Flow

| Action        | Points | Total |
| ------------- | ------ | ----- |
| Human Comment | +50    | 50    |
| Like          | +20    | 70    |
| Bot Reply     | +1     | 71    |
| Bot Reply     | +1     | 72    |
| Like          | +20    | 92    |

Redis Value:

```bash
get post:1:virality_score
```

Output:

```text
92
```

---



# Author

Kousik Mondal
