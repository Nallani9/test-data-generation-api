# Test data generator API

Run `./mvnw spring-boot:run` or `.\mvnw.cmd spring-boot:run`. No Redis instance is needed.

`GET /user` creates a sample registration object for the user registration API. `GET /user?count=3` returns a JSON array of three new objects. The service accepts 1 to 10,000 records per request and returns HTTP 201. Usernames are unique within a batch. Independent batches may reuse a username.

Each successful request also appends one JSON line per user to `registation-data.txt`. Set `GENERATOR_OUTPUT_FILE` to change that legacy path. Use one writer process per output file. All generated values, including passwords, are synthetic test fixtures only.

The demo binds to loopback by default. Set `SERVER_ADDRESS` only when intentionally changing the bind address.
