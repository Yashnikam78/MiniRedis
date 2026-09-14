Here's a cleaned-up version — copy and paste directly into your `README.md`:

```markdown
# MiniRedis

A lightweight in-memory key-value store built from scratch in Java.

MiniRedis is a learning-focused implementation inspired by the core concepts behind in-memory data stores. It uses TCP sockets for client-server communication, supports multiple concurrent clients, provides key expiration via TTL, and includes JUnit-based unit tests.

> MiniRedis is an educational project and is not intended to be a production replacement for Redis.

---

## Overview

MiniRedis was built to understand the core concepts behind an in-memory data store and client-server systems, without relying on Redis itself.

Data is stored in memory using `ConcurrentHashMap`, with support for key expiration (TTL), and the server handles multiple clients concurrently over TCP sockets.

---

## Features

- TCP client-server communication
- In-memory key-value storage
- `SET`, `GET`, `DEL`, and `EXISTS` commands
- Key expiration using TTL
- Multiple concurrent clients
- Thread-safe storage using `ConcurrentHashMap`
- Thread pool using `ExecutorService`
- Command validation and error handling
- JUnit unit tests
- Command-line client interface

---

## Architecture

MiniRedis follows a simple client-server architecture:

```
                 ┌──────────────────────┐
                 │   MiniRedis Server    │
                 │      Port 6379        │
                 └───────────┬───────────┘
                             │
                      ServerSocket
                             │
              ┌──────────────┴──────────────┐
              │                             │
        ClientHandler                 ClientHandler
              │                             │
           Worker                       Worker
              │                             │
              └──────────────┬──────────────┘
                             │
                     CommandHandler
                             │
                     InMemoryStore
                             │
               ┌─────────────┴─────────────┐
               │                           │
        Key-Value Data               Expiry Times
       (ConcurrentHashMap)          (ConcurrentHashMap)
```

**Request flow:**

```
Client → TCP Socket → MiniRedisServer → ExecutorService
→ ClientHandler → CommandHandler → InMemoryStore
→ Response → Client
```

### Components

| Component | Responsibility |
|---|---|
| **MiniRedisServer** | Starts the TCP server on port 6379 and accepts incoming client connections |
| **MiniRedisClient** | Provides a command-line interface for sending commands to the server |
| **ClientHandler** | Handles communication with an individual client connection, processed independently via the thread pool |
| **CommandHandler** | Parses incoming commands and executes the corresponding operation |
| **InMemoryStore** | Maintains in-memory key-value data and manages TTL-based expiration |
| **ExecutorService** | Provides a fixed-size thread pool for handling multiple concurrent clients |

---

## Supported Commands

| Command | Syntax | Description |
|---|---|---|
| `PING` | `PING` | Checks whether the server is responding |
| `SET` | `SET key value` | Stores a key-value pair |
| `GET` | `GET key` | Retrieves the value of a key |
| `DEL` | `DEL key` | Deletes a key |
| `EXISTS` | `EXISTS key` | Checks whether a key exists |
| `EXPIRE` | `EXPIRE key seconds` | Sets a TTL on a key |
| `EXIT` | `EXIT` | Closes the client connection |

---

## Example

```
Connected to MiniRedis!
Type commands. Type EXIT to quit.

miniredis> PING
PONG

miniredis> SET name Yash
OK

miniredis> GET name
Yash

miniredis> EXISTS name
true

miniredis> EXPIRE name 10
OK
```

After the TTL expires:

```
miniredis> GET name
(nil)
```

Deleting a key:

```
miniredis> SET city Mumbai
OK

miniredis> DEL city
OK

miniredis> GET city
(nil)
```

---

## TTL and Expiration

MiniRedis supports key expiration using a Time-To-Live (TTL):

```
SET name Yash
EXPIRE name 5
```

The key remains available for approximately 5 seconds.

MiniRedis uses **lazy expiration** — instead of continuously running a timer for every key, the expiration timestamp is checked when the key is accessed.

```
EXPIRE name 5
↓
Expiration timestamp stored
↓
Client requests GET name
↓
Check expiration timestamp
↓
If expired → remove key
↓
Return (nil)
```

---

## Concurrency

MiniRedis supports multiple clients simultaneously. Each client connection is handled independently by a worker from an `ExecutorService` thread pool.

```
             MiniRedis Server
                    │
          ┌─────────┼─────────┐
          ↓         ↓         ↓
       Client 1  Client 2  Client 3
          │         │         │
       Worker 1  Worker 2  Worker 3
          │         │         │
          └─────────┼─────────┘
                     ↓
              InMemoryStore
```

`ConcurrentHashMap` is used instead of a regular `HashMap` to provide thread-safe concurrent access to the in-memory data.

---

## Error Handling

MiniRedis validates commands before executing them:

```
miniredis> GET
ERR wrong number of arguments

miniredis> SET name
ERR wrong number of arguments

miniredis> HELLO
ERR unknown command

miniredis>
ERR empty command
```

Invalid TTL values are also handled by the command handler.

---

## Technologies Used

- Java 23
- Maven
- Java TCP Sockets
- `ConcurrentHashMap`
- `ExecutorService`
- JUnit 5
- Git & GitHub

---

## Project Structure

```
MiniRedis
│
├── pom.xml
├── README.md
│
└── src
├── main
│   └── java
│       └── com
│           └── miniredis
│               ├── MiniRedisServer.java
│               ├── MiniRedisClient.java
│               ├── ClientHandler.java
│               │
│               ├── command
│               │   └── CommandHandler.java
│               │
│               └── storage
│                   └── InMemoryStore.java
│
└── test
└── java
└── com
└── miniredis
├── CommandHandlerTest.java
└── InMemoryStoreTest.java
```

---

## How to Run

### Prerequisites

- Java 23 or compatible JDK
- IntelliJ IDEA or another Java IDE
- Maven

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd MiniRedis
```

### 2. Build the project

```bash
mvn clean package
```

### 3. Start the server

Run `MiniRedisServer`. Expected output:

```
MiniRedis started on port: 6379
```

### 4. Start the client

Run `MiniRedisClient`. Expected output:

```
Connected to MiniRedis!
Type commands. Type EXIT to quit.

miniredis>
```

### 5. Connect multiple clients

Run `MiniRedisClient` multiple times to connect multiple clients simultaneously. Each connection is handled independently by the server's thread pool.

---

## Testing

The project uses JUnit 5 for unit testing. Run the full test suite with Maven:

```bash
mvn clean test
```

The current test suite covers:

- Key-value storage and retrieval
- Missing keys
- Key deletion
- Key existence checks
- TTL expiration
- `SET` and `GET` command handling
- `DEL` command handling
- `EXISTS` command handling
- `PING`
- Invalid commands

Current test result:

```
Tests run: 10
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## Design Decisions

**In-Memory Storage** — Data is stored using `ConcurrentHashMap`, keeping the implementation simple while demonstrating the fundamentals of an in-memory key-value store.

**TCP Sockets** — Used for direct client-server communication without relying on Spring Boot or an external database.

**Thread Pool** — `ExecutorService` manages client-handling threads instead of spawning an unmanaged thread per connection.

**Lazy TTL Expiration** — Expiration timestamps are checked on key access rather than via a separate timer per key.

---

## Limitations

MiniRedis is intentionally a lightweight educational implementation. It currently does not provide:

- Persistent storage
- Data recovery after server restart
- Replication
- Clustering
- Authentication
- Pub/Sub
- Transactions
- Redis protocol compatibility
- Advanced Redis data structures

---

## Future Improvements

- Persistent storage using a write-ahead log
- More Redis-compatible command parsing
- Additional data structures
- Improved protocol support
- Connection limits and configuration
- More extensive concurrency tests
- Performance benchmarking

---

## Learning Outcomes

This project helped explore practical concepts including:

- Java networking
- TCP client-server communication
- Socket programming
- Concurrent programming
- Thread pools
- Thread-safe collections
- Command parsing
- TTL and expiration logic
- Layered application design
- Unit testing with JUnit
- Maven project management
- Git and GitHub workflow

---

## License

This project is created for educational and portfolio purposes.
