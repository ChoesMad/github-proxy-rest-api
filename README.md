# GitHub Proxy

A simple REST API that acts as a proxy between a client and the
[GitHub REST API](https://docs.github.com/en/rest). It exposes a single endpoint
that returns all of a given GitHub user's repositories (excluding forks), each
with its list of branches and the SHA of the last commit on every branch.

## Built With

* [Java 25](https://openjdk.org/projects/jdk/25/)
* [Spring Boot 4](https://spring.io/projects/spring-boot)
* [Gradle (Kotlin DSL)](https://gradle.org/)
* [WireMock](https://wiremock.org/) (integration tests)

## Getting Started

Follow these steps to get a local copy up and running.

### Prerequisites

* JDK 25
* An internet connection

### Installation

1. Clone the repository:

```bash
   git clone https://github.com/ChoesMad/github-proxy-RestApi.git
   ```

2. Open the project in your IDE.
3. Run the application:

```bash
   ./gradlew bootRun
   ```

The application starts on port `8080` by default.

The GitHub API base URL is configurable via the `github.api.base-url` property
(defaults to `https://api.github.com`), for example:

```bash
./gradlew bootRun --args="--github.api.base-url=https://api.github.com"
```

## Running the Tests

```bash
./gradlew test
```

## Usage

### Endpoint

```
GET /users/{username}/repositories
```

Returns the list of `{username}`'s repositories that are not forks. For each
repository it returns the repository name, the owner's login, and the list of
branches with each branch's name and last commit SHA.

### Example Response

`200 OK`

```json
\[
  {
    "repositoryName": "example-repo",
    "ownerLogin": "ChoesMad",
    "branches": \[
      {
        "name": "main",
        "lastCommitSha": "abc123"
      },
      {
        "name": "develop",
        "lastCommitSha": "def456"
      }
    ]
  }
]
```

### Error Handling – User Not Found

If the GitHub user does not exist, the endpoint returns `404 Not Found` with the
following response body:

```json
{
  "status": 404,
  "message": "User not found"
}
```

