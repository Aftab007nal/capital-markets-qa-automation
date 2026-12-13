# Capital Markets OMS API Automation Framework

A modular REST API test automation framework built with **Java 17, REST Assured, TestNG, Jackson, and Allure Reporting**, modeled around Order Management System (OMS) workflows in Indian capital markets—covering Equity and Derivatives (`FUTIDX` / `OPTIDX`) order lifecycles, Order Book retrieval and filtering, data-driven order execution, lot-size boundary checks, POJO serialization, negative rejection paths, and API SLA latency validation.

## Tech Stack
- **Language:** Java 17
- **Build & Dependency Management:** Maven
- **API Automation:** REST Assured 5.5.0
- **Test Runner:** TestNG 7.10.2 (`@DataProvider`, `SoftAssert`, XML Suite Execution)
- **JSON Serialization:** Jackson Databind (`@JsonIgnoreProperties`, POJO $\leftrightarrow$ JSON)
- **Reporting:** Allure Report (`AllureRestAssured` automated HTTP request/response attachment logging)
- **CI/CD:** GitHub Actions (automated Maven regression run on push/PR)

## Project Structure
```text
capital-markets-qa-automation/
 ├── .github/workflows/
 │    └── maven-tests.yml                  # GitHub Actions CI pipeline
 ├── src/
 │    ├── main/java/pojo/
 │    │    ├── OrderRequest.java           # Equity order request payload POJO
 │    │    ├── OrderResponse.java          # Order API response POJO
 │    │    ├── DerivativeOrderRequest.java # F&O (FUTIDX/OPTIDX) payload & lot multiplier POJO
 │    │    └── OrderBookEntry.java         # Order Book record POJO
 │    └── test/
 │         ├── java/unitTests/
 │         │    ├── BaseApiTest.java                  # Shared RequestSpecification & Allure filter
 │         │    ├── EquityOrderLifecycleTest.java     # Equity CRUD lifecycle (POST, GET, PUT, DELETE)
 │         │    ├── DerivativeOrderLifecycleTest.java # Index Futures & Options lifecycle + 404 check
 │         │    ├── OrderBookApiTest.java             # Full Order Book & clientId filter deserialization
 │         │    ├── DataDrivenOrderApiTest.java       # @DataProvider multi-symbol execution
 │         │    ├── OrderBoundaryDataTest.java        # Lot-size & edge-case quantity checks
 │         │    ├── OrderNegativeApiTest.java         # 404 handling & response-time SLA checks
 │         │    └── OrderSerializationTest.java       # Jackson POJO serialization/deserialization checks
 │         ├── java/utils/
 │         │    └── ConfigReader.java                 # Externalized environment & CLI config loader
 │         └── resources/
 │              └── config.properties               # Base URI, auth token & endpoint definitions
 ├── testng.xml                                     # Master TestNG regression suite
 ├── pom.xml                                        # Maven dependencies & Surefire/Allure plugins
 └── README.md                                      # Framework documentation