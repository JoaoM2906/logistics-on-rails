# Database Connection (SimpleServer)

This project includes a lightweight Java HTTP server (`SimpleServer`) that connects to an Oracle database to retrieve scheduling and train physics data.

## How it reads configuration
`SimpleServer` reads the DB credentials from the environment:

- `DB_URL` - JDBC URL (e.g. `jdbc:oracle:thin:@dbhost:1521/service`)
- `DB_USER` - DB username
- `DB_PASS` - DB password

If these are not set, the server will fall back to development defaults (only for local testing).

## Running
1. Create a `.env` or export env vars in your shell, or set them in your IDE run configuration.
2. Start the server from the `Src` module (Maven/IDE) or via `java -cp target/... transport.app.SimpleServer`.

## Health endpoint
A simple health check endpoint is available:

- GET http://localhost:8080/api/health

It returns `{ "status": "ok" }` when the database connection is available.

## Security note
Do not commit real credentials to version control. Use environment variables or a proper secrets manager in production.
