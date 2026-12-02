# sb-hotel: Hotel-Backend

Spring Boot service for a small hotel domain (rooms, guests, bookings, payments) persisted with [EclipseStore](https://eclipsestore.io). It exposes the data over a REST API and as MCP tools at `/mcp` for LLM clients. See the [root README](../README.md) for how it fits with the clients.

- Java 25, Spring Boot 4.1, Spring AI 2.0 (MCP server, stateless, Streamable HTTP)
- EclipseStore 4.2 with GigaMap and JVector for guest similarity search
- Ports & adapters per domain module: see [`docs/`](docs)

## Build & run

Run from the `sb-hotel` directory:

```bash
./gradlew bootRun     # http://localhost:8080
./gradlew test
./gradlew build
```

`bootRun` and `test` add `--add-modules=jdk.incubator.vector`, which JVector needs. Add it yourself when running the app outside Gradle (IDE, `java -jar`).

### Configuration

| Variable | Purpose | Default |
|----------|---------|---------|
| `ES_PATH` | EclipseStore storage directory (`eclipsestore.path`) | `sb-hotel/es/ittage` |

The path is resolved against the working directory of the process.

## MCP

Endpoint: `http://localhost:8080/mcp` (server name `eclipsestore-mcp`). Every tool result has the server-side processing time in its `_meta.durationMs` field (see `config/McpToolConfig.java`).

| Tool | Purpose |
|------|---------|
| `getFilteredHotel` | Rooms, guests, bookings and payments matching filter criteria (`_gte`, `_lte`, `_contains`, `_in` suffixes) |
| `getGuestKnowledge` | Everything about one guest: bookings, rooms, payments |
| `getBookingKnowledge` | Everything about one booking: guests, room, payments |
| `getHotelStatistics` | Number of guests, rooms, bookings and payments |
| `getBookings` | Bookings overlapping an optional date range |
| `getPayments` | Payments in an optional date range, e.g. open payments |
| `findSimilarGuests` | Guests most similar to an existing guest (vector search) |
| `searchGuestsByProfile` | Guests most similar to a described profile (vector search) |

New tool classes must be registered in `config/McpToolConfig.java`.

## REST API

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI: http://localhost:8080/v3/api-docs

| Resource | Endpoints |
|----------|-----------|
| `/rooms` | `GET`, `POST`, `DELETE /{id}` |
| `/guests` | `GET`, `GET /{id}`, `GET ?limit=`, `GET /count`, `GET /knowledge/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`, `POST /bamm` (load test: creates 1,000,000 guests) |
| `/bookings` | `GET`, `POST`, `DELETE /{id}` |
| `/payments` | `GET`, `GET /{id}`, `POST` |
| `/rpc/bookings` | `POST`, `POST cancelAndRefund`, `POST exportAllBookingsAsCSV`, `POST exportAllBookingsByGivenFormat`, `POST archiveBooking`, `GET archiveBooking/{id}` |

### Example requests

POST http://localhost:8080/rooms
```json
{
  "name": "Jajce",
  "defaultPrice": 123.45,
  "sqm": 167,
  "canBeUsedWithHandicaps": false,
  "state": "FREE",
  "availableSince": "2010-05-01"
}
```

POST http://localhost:8080/guests
```json
{
  "firstName": "Sam",
  "lastName": "Oldman",
  "age": 34,
  "address": {
    "street": "Ulica Petra Preradovića 225",
    "postalCode": 31400,
    "city": "Đakovo",
    "state": "HR"
  }
}
```

POST http://localhost:8080/bookings
```json
{
  "guests": [
    {
      "firstName": "Sam",
      "lastName": "Newman",
      "age": 34,
      "address": {
        "street": "Ulica Petra Preradovića 225",
        "postalCode": 31400,
        "city": "Đakovo",
        "state": "HR"
      }
    },
    {
      "firstName": "Ana",
      "lastName": "Newman",
      "age": 15
    }
  ],
  "room": {
    "id": "04c1efa6-f549-4af9-8fa3-89c723b05a53"
  },
  "from": "2026-10-03",
  "to": "2026-10-07"
}
```

POST http://localhost:8080/payments (`booking` is a booking object as returned by `GET /bookings`)
```json
{
  "booking": { "id": "<booking id>", "...": "..." },
  "paymentProviderId": "stripe_1a2b3c4d5e6",
  "paymentDate": 1790000000000
}
```

## Dummy data

`scripts/seed/` has standalone Python 3 scripts (standard library only, no
pip install needed) that seed the running app with dummy data via its REST
API: 100 rooms, 200 guests (all continents, ages 3-90), 500 bookings
spread across 2026 (2-14 nights each, non-overlapping per room), and payments
for 80% of the bookings.

Start the app first, then from the `sb-hotel` directory run:

```shell
python3 scripts/seed/seed_all.py
```

This runs `seed_rooms.py`, `seed_guests.py`, `seed_bookings.py`, and
`seed_payments.py` in order (later scripts reference entities created by
the earlier ones, fetched live via `GET /rooms`, `GET /guests` and
`GET /bookings`). They can also be run individually, e.g. to add more
bookings on top of existing data:

```shell
python3 scripts/seed/seed_rooms.py --count 50
python3 scripts/seed/seed_guests.py --count 100
python3 scripts/seed/seed_bookings.py --count 200
python3 scripts/seed/seed_payments.py --fraction 0.5
```

Common options:
- `--base-url` - target server (default `http://localhost:8080`), all scripts
- `--seed` - fix the random seed for reproducible output, all scripts
- `--count` - how many entities to create (default 100/200/500 for rooms/guests/bookings; for payments the maximum, default all selected bookings), individual scripts only
- `--fraction` - share of bookings that get a payment (default 0.8), `seed_payments.py` only
