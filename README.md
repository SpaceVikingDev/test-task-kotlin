# Deblock Flights

`GET /flights` searches CrazyAir and ToughJet concurrently and returns a JSON array ordered by total fare, lowest first.

## Run and test

Use JDK 21 and the included Gradle wrapper. The build generates the HTTP interface and response model from the [OpenAPI contract](docs/openapi/deblock-flights-openapi.yaml).

```sh
./gradlew build
./gradlew :deblock-flights-adapters:bootRun
```

Run `./gradlew test` for tests alone. [SearchFlightsComponentTest](deblock-flights-adapters/src/test/kotlin/org/deblock/exercise/component/SearchFlightsComponentTest.kt) runs Spring Boot and WireMock on random ports, sends a real HTTP search, checks both supplier requests, and verifies the complete ordered response. Tests need no external services.

For manual searches, start the suppliers or point `CRAZY_AIR_URL` and `TOUGH_JET_URL` at their search endpoints before running `bootRun`. The defaults are `http://localhost:8081/flights` and `http://localhost:8082/flights`. Both endpoints accept a JSON POST and return a JSON array. The assignment provides no live endpoints.

```sh
curl 'http://localhost:8080/flights?origin=LHR&destination=AMS&departureDate=2030-06-01&returnDate=2030-06-05&numberOfPassengers=2'
curl 'http://localhost:9001/actuator/health'
```

## Architecture

- [Domain](deblock-flights-domain) owns the search criteria, flight times and fare rules. It uses Kotlin and the JDK.
- [Application](deblock-flights-application) defines the `SearchFlightsPort` input port and the `RetrieveFlightsPort` output port. `SearchFlightsUseCase` dispatches all supplier requests concurrently, then merges and sorts successful results with a Java Stream. The module depends only on the domain and the Kotlin standard library.
- [Adapters](deblock-flights-adapters) contains the Spring Boot application, generated HTTP contract, endpoint, supplier clients and mappers. Spring supplies a virtual-thread executor and propagates `X-Request-Id` to both suppliers.

To add a supplier, implement `RetrieveFlightsPort` as a Spring bean, configure its HTTP client, and test its mapping. Spring injects all implementations into the use case.

## Search rules and assumptions

- Airport codes must be distinct and contain three uppercase ASCII letters. The return date may equal the departure date. A search accepts 1–4 passengers. Invalid input returns `400` with a problem detail.
- Prices are totals for the party. CrazyAir supplies `price` directly. ToughJet uses `basePrice × (1 − discount / 100) + tax`. All inputs keep their decimal precision. Only the final `fare` is rounded to two decimal places with `BigDecimal` and `HALF_UP`. For example, a base price of 100.004, a 12.5% discount and 8.454 tax produce a JSON fare of `95.96`.
- CrazyAir local times retain their original wall-clock values. ToughJet instants retain the UTC suffix (`Z`). This avoids assuming a time zone for an airport.
- A supplier reports no matches with a successful `[]` response. A `404` counts as a failed search because neither supplier defines it as an empty result. If any supplier succeeds, the API returns `200` with the available flights. If all fail, it returns `502`.
- Supplier logs include the request ID, supplier name and either the result count or the failure category. The client distinguishes timeouts, connection failures, rejected requests, rate limits, supplier outages and invalid responses. It keeps supplier payloads out of error logs and public error messages. The [HTTP settings](deblock-flights-adapters/src/main/resources/application.yaml) default to a 500 ms connection timeout and a 2 s read timeout per supplier.

---

## Submission Instructions

Once you have completed the assignment, please add `kamil-deblock` as collaborator to the repository

---

**Deblock - Problem to be solved**

**Background:**

DeblockFlights is a flights search solution which aggregates flight results initially from 2 different suppliers (CrazyAir and ToughJet). A future iteration (not part of the test) may add more suppliers.


**What is required:**

Hexagonal architecture is preferred, but not mandatory: https://www.baeldung.com/hexagonal-architecture-ddd-spring
Kotlin is what we use.

Use this GitHub repository as a base to implement the Deblock Flights service that should produce an aggregated result from both CrazyAir and ToughJet.
The result should be a JSON response which contains a list of flights ordered by fare which has the following attributes:

**Deblock Flights API**

**Request**

| Name | Description |
| ------ | ------ |
| origin | 3 letter IATA code(eg. LHR, AMS) |
| destination | 3 letter IATA code(eg. LHR, AMS) |
| departureDate | ISO_LOCAL_DATE format |
| returnDate | ISO_LOCAL_DATE format |
| numberOfPassengers | Maximum 4 passengers |

**Response**

| Name | Description |
| ------ | ------ |
| airline | Name of Airline |
| supplier | Eg: CrazyAir or ToughJet |
| fare | Total price rounded to 2 decimals |
| departureAirportCode | 3 letter IATA code(eg. LHR, AMS) |
| destinationAirportCode | 3 letter IATA code(eg. LHR, AMS) |
| departureDate | ISO_DATE_TIME format |
| arrivalDate | ISO_DATE_TIME format |

The service should connect to the both the suppliers using HTTP.

**CrazyAir API**

**Request**

| Name | Description |
| ------ | ------ |
| origin | 3 letter IATA code(eg. LHR, AMS) |
| destination | 3 letter IATA code(eg. LHR, AMS) |
| departureDate | ISO_LOCAL_DATE format |
| returnDate | ISO_LOCAL_DATE format |
| passengerCount | Number of passengers |

**Response**


| Name | Description |
| ------ | ------ |
| airline | Name of the airline |
| price | Total price |
| cabinclass | E for Economy and B for Business |
| departureAirportCode | Eg: LHR |
| destinationAirportCode | Eg: LHR |
| departureDate | ISO_LOCAL_DATE_TIME format |
| arrivalDate | ISO_LOCAL_DATE_TIME format |

**ToughJet API**

**Request**

| Name | Description |
| ------ | ------ |
| from | 3 letter IATA code(eg. LHR, AMS) |
| to | 3 letter IATA code(eg. LHR, AMS) |
| outboundDate |ISO_LOCAL_DATE format |
| inboundDate | ISO_LOCAL_DATE format |
| numberOfAdults | Number of passengers |

**Response**

| Name | Description |
| ------ | ------ |
| carrier | Name of the Airline |
| basePrice | Price without tax(doesn't include discount) |
| tax | Tax which needs to be charged along with the price |
| discount | Discount which needs to be applied on the price(in percentage) |
| departureAirportName | 3 letter IATA code(eg. LHR, AMS) |
| arrivalAirportName | 3 letter IATA code(eg. LHR, AMS) |
| outboundDateTime | ISO_INSTANT format |
| inboundDateTime | ISO_INSTANT format |

**What you need to provide:**

- A solution that meets the above requirements.
- Write clean, maintainable code following established design principles (e.g., SOLID) and coding standards.
- Ensure the code is extensible to multiple suppliers.
- There is no need to complete the 100% of the exercise, as long as you show that you are in the right path, you solution is scalable, the testing is good and that you understand OO principles we will be happy.

- Use the Streams
- Good use of Spring
- Use of ControllerAdvice (or equivalent) for error handling

- Implement good unit testing, there is no need for 100% coverage, we want to check your unit testing practices
- At least one Spring integration tests, the full happy path. Mock suppliers responses using wiremock, or just mock the method when the supplier retrieves data.

**Bonus:**
- Please show an appreciation for Parallelism
- Ensure there is request validation
- Good use of interfaces. e.g. Supplier hidden behind an interface so adding a new supplier should be relatively easy
  
**Don't do:**
- Do NOT over-engineer your solution; keep it simple!

**Note**

Please clone this project then create your own repository from it. Do not fork/branch this project when creating your solution as it will be visible to other applicants.
