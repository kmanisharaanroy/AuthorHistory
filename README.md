# AuthorHistory

## Overview

AuthorHistory is a small Java command-line program that retrieves an author's `about` text and article titles from the HackerRank JSON Mock API. It uses an article's `title` when present, falls back to `story_title`, and skips articles without either value.

## Technologies

- Java 17
- Maven
- Gson 2.11.0 for JSON parsing
- Java `HttpClient` for HTTP requests
- JUnit Jupiter 5.11.4 for tests

## Local setup and usage

Install Java 17 or newer and Maven, then run these commands from the project directory:

```sh
mvn clean test
```

Run the program with an author username:

```sh
mvn exec:java -Dexec.args="olalonde"
```

If no username is supplied, the program uses `olalonde`. Running the program requires network access to `https://jsonmock.hackerrank.com/api`. Unit tests use a local HTTP server and do not call the external API.

## AI tools used

- **GitHub Copilot**: reviewed Design Approach; reviewed `Main.java` against the requested pagination, fallback, null/empty, and HTTP-handling cases; added focused JUnit tests using a local HTTP server; and drafted this README.

No other AI tools were used for this work.

## Known limitations

- The API base URL is fixed to the HackerRank JSON Mock API for normal program execution.
- The program expects valid JSON responses containing `total_pages` and the expected response fields. Missing or malformed pagination metadata and unexpected JSON shapes can cause runtime errors.
- The author argument must be non-null; a null value is not validated.
- Requests are made sequentially and have no explicit timeout or retry policy.
- The output prints the author description and article titles as a single list, without labeling or separating the two kinds of entries.
