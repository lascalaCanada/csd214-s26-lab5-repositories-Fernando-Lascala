***

## 🛑 CSD214 S26 Lecture 7: The Repository Pattern & Abstraction Layers
This repository serves as the official base for the [**CSD214 Lecture 7 In-Class Exercise and Lab 5 Preparation**](https://docs.google.com/document/d/1naWgzt2X1AGIbOvj9BiYaqkcTuNx5Z33HAvuHc7JQRA/edit?usp=sharing). Building upon the JPA and Hibernate mappings established in Lecture 6, we are now abstracting our data-access logic behind a clean **Repository Layer** to decouple our database queries from our core CLI business logic [6, 7].

### **Repository Implementation Overview**
The `bookstore.repositories` package contains the boundary layers designed to isolate our database plumbing (the `EntityManager` and transactions) from the user interface [6, 7]:

*   **Decoupled Architecture (Outcome 4.2):** We define an `IRepository<T>` interface acting as a generic contract [6]. The CLI controller (`App.java`) is completely isolated from database transactions and Hibernate sessions [6].
*   **The "Upsert" Pattern:** `ProductRepository.java` handles both creation (`persist`) and updating (`merge`) dynamically inside its `save()` method, hiding persistence complexities [7].
*   **Optimized Aggregate Operations:** Includes an optimized `count()` query to verify stock size [7] and a bulk `deleteAll()` operation to drop database records in a single transactional query, avoiding the performance penalties of the N+1 Query Problem.
*   **Polymorphic Persistence:** Safely persists and retrieves books, magazines, tickets, tires, and batteries polymorphically inside a Single-Table inheritance structure.

***
***

# Bookstore CLI Application
- for the csd214 course summer 26 delivery: [course outline](https://welearn.saultcollege.ca/shared/CourseOutlines/csd214_Course_Outline.pdf)
> - [git repository](https://github.com/fcarella/lab1-exercise-fred-carella-csd214-s26)
> - [based on bookstore (git repository): ](https://github.com/fcarella/bookstore-2026-01-30)
> - [this exercise is covered in this lecture...](https://docs.google.com/document/d/1naWgzt2X1AGIbOvj9BiYaqkcTuNx5Z33HAvuHc7JQRA/edit?usp=sharing)
- A console-based Java application for managing a bookstore inventory, performing sales, and tracking cash flow. This project demonstrates object-oriented programming concepts including inheritance, polymorphism, and interface implementation in Java 25.

## Features

*   **Inventory Management (Polymorphic DTO Layer):**
    *   **Books:** Manage items with Title, Author, Price, and Copies.
    *   **Magazines:** Manage periodicals with Order Quantity and Issue Date.
    *   **Disc Magazines:** Specialized magazines that include a disc.
    *   **Tickets:** Simple saleable items with a description and price.
    *   **Vehicle Parts (Lab 1 Exercise):** Expanded inventory to include **Tires** (Diameter) and **Batteries** (Cold Cranking Amps) via a new Automotive hierarchy.
*   **Data Access Abstraction (Repository Pattern):**
    *   Clean separation of presentation logic (DTOs) from database schemas (Entities) [6].
    *   A generic repository contract (`IRepository`) to standardise CRUD lifecycle operations [6].
    *   Encapsulated Hibernate transactions and "Upsert" logic within the data layer [6].
*   **CRUD Operations:** Create, Read, Update, and Delete items.
*   **Sales System:** Sell items to decrement inventory count and increase the Cash Till total.
*   **Data Generation:** Uses `JavaFaker` to populate the database with realistic dummy data for both Bookstore and Auto-Shop departments.
*   **Menu System:** Interactive console menu for navigation.

## Class Hierarchy

![Class Diagram](documentation/bookstore-2026-01-30-142617.png)

The hierarchy implements the following structure:
*   **SaleableItem (Interface):** Defines `sellItem()` and `getPrice()`.
*   **Editable (Abstract):** Handles console input/output and parsing.
*   **Publication:** Base class for Books and Magazines (Title, Price, Copies).
*   **VehiclePart (Lab 1 Exercise):** Base abstract class for the automotive department (Manufacturer, Price).
    *   `Tire` and `Battery` concrete classes implement specific automotive attributes.

## Prerequisites

*   **Java JDK:** Version 25
*   **Maven:** 3.6+
*   **Docker Desktop:** To host containerized MySQL

## Dependencies

*   [JavaFaker](https://github.com/DiUS/java-faker) (1.0.2): For generating random test data.
*   [JUnit 5](https://junit.org/junit5/) (5.10.0): For unit testing.
*   [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (8.2.0): To establish connection driver channels.
*   [Hibernate Core](https://hibernate.org/) (6.6.1.Final): JPA Implementation engine.

## How to Run

1.  **Start your database container:**
    ```bash
    docker-compose up -d
    ```

2.  **Compile the project:**
    ```bash
    mvn clean compile
    ```

3.  **Run the application:**
    ```bash
    mvn exec:java -Dexec.mainClass="bookstore.Main"
    ```

## Usage

Upon starting, the application will automatically populate the database if it detects an empty schema. You will see the following menu:

```text
***********************
 1. Add Items (Repository Save)
 2. Edit Items (Repository Save/Update)
 3. Delete Items (Repository Delete)
 4. Sell item(s) (Logic & Repo Sync)
 5. List items (Polymorphic Filtering)
99. Quit
***********************
```

## LAb 5 - Reflection

### 1. The Power of the Interface
* When I changed the active repository between "InMemoryRepository", "H2Repository", and "ProdutRepository", inside of "Main.java". This is possible because "App.java" does not depend on a concrete implementarion; intead, it depends entirely on the "IRepository<Product>" interface. This shows how polymorphism and interfaces allow us to swap the structure layer without breaking the user interface or business logic.

* In a real development team, this approach increases productivity. One developer can focus entirely on creating UI menus and business rules using a simple mock list, while another developer works at the same time to configure complex database and Hibernate settings. AS long as both developers follow the rules defined in the interface contract, their parts will connect perfectly.

### 2. Algorithmic Complexity (O(n)) vs (O(1))
* Implementing the "HashMap" repository was a good experience to see the difference between data structure. In the standard "ArrayList", looking up an object by DI requires an $O(n)$ linear scan, which means the program must check every single item in the list one by one. In contrast, the "HaspMap" uses a key-based index to achieve a constant-time lookup ($O(1)$), finding the element instantly.

* When testing locally with just 3 or 4 items, both stragies feel identical to the user in the terminal because modern computers are very fast. However, for real enterprise applications that handle thousands of requests per second and millions of products, an $O(n)$ structures is necessary to keep the system fast and scalable as the data grows.

### 3. Volatility vs Persistence
* The main difference is that RAM-based repositories are volatile (all data is lost when the application stops), while SQL-based databased provide permanent persistence on the physical disk.

* **In-Memory Repositories:** These are much better during early stages of development and when running automated unit tests. They don't need any complex database configuration, they have zero network delay, and they always start fresh, which makes testing fast and safe.
* **SQL Database Repositories:** These are necessary for production environments. They ensure that data is never lost., handle multiple users accessing the application at the same time safely, and allow the system to handle advanced queries that simple RAM list cannot support.

### 4. The Manual IoC Experience
* Moving all the "new" keyword out of the application classes and putting them only inside "Main.java" was a major improvement. This manual inversion of Control (IoC) makes our system much easier to test because we can now inject a mock or memory repository in the "App" constructor during tests without touching the main application code.

* This manual setup shows exactly what Spring Boot does automatically behind the scenes. In advanced projects, instead of writing a manual `switch-case` menu like we did in `Main.java`, Spring Boot acts as an automated Dependency Injection container. It automatically finds the classes, manages their creation, and injects the right dependencies where they are needed, removing the need for manual boilerplate code.