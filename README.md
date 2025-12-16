HotelReservationSystem
=====================

Overview
--------
This is a small in-memory hotel reservation example in Java. It provides a `Service` class that manages rooms, users, and bookings. The project includes:

- src/main/java/com/medev/hotel: core domain classes (Service, Room, User, Booking, RoomType)
- src/main/java/com/medev/Main.java: interactive console program to exercise the API
- src/test/java/...: JUnit tests for `Service`
- pom.xml: Maven build file (JUnit and exec-maven-plugin are configured)

Note: `pom.xml` currently sets `<maven.compiler.source>` to 25. Ensure a compatible JDK is used, or change the properties to a supported version in `pom.xml` (for example `17`).

API Documentation (classes & public methods)
-------------------------------------------
Package: `com.medev.hotel`

1) Service

- void setRoom(int roomNumber, RoomType roomType, int roomPricePerNight)
  - Create a room (or update an existing room with the same number).
  - Throws IllegalArgumentException if `roomPricePerNight <= 0`.

- void setUser(int userId, int balance)
  - Create a user with the given initial balance.
  - Throws IllegalArgumentException if `userId <= 0` or `balance < 0`.
  - If a user with the same id already exists, this method does nothing.

- void bookRoom(int userId, int roomNumber, LocalDate checkIn, LocalDate checkOut)
  - Attempt to create a booking for `userId` on `roomNumber` from `checkIn` (inclusive) to `checkOut` (exclusive).
  - Validations and behaviors:
    - If `checkIn` is equal to or after `checkOut`, booking is rejected and an error message is printed.
    - If the user or room is not found, an IllegalArgumentException is thrown.
    - The total price is `pricePerNight * nights` where `nights = days between checkIn and checkOut`.
    - If the user balance is less than total price the booking is rejected (error printed).
    - If the room is already booked for any overlapping dates the booking is rejected (error printed).
    - On success a Booking object is created (stored in memory) and the user's balance is decreased by the total price. A success message is printed.

- void printAll()
  - Prints all rooms and bookings (bookings printed newest-first).

- void printAllUsers()
  - Prints all users (newest-first) with their balances.

- Optional<User> findUserById(int userId)
  - Returns the User if present.

2) Room

- Constructor: Room(int roomNumber, RoomType roomType, int pricePerNight)
- Getters: getRoomNumber(), getRoomType(), getPricePerNight()
- Setters: setRoomType(RoomType), setPricePerNight(int)

3) User

- Constructor: User(int userId, int balance)
- Getters: getUserId(), getBalance()
- updateBalance(int amount): adjusts the balance by `amount` (can be negative to reduce balance)

4) Booking

- Booking(User user, Room room, LocalDate checkIn, LocalDate checkOut, int nights)
- Getters: getUser(), getRoomSnapshot(), getCheckIn(), getCheckOut(), getTotalPrice(), getNights()
- boolean overlaps(LocalDate newCheckIn, LocalDate newCheckOut)
  - Used by Service to detect booking overlap. It returns true if the two ranges overlap according to the current logic in `Booking`.

5) RoomType (enum)

- STANDARD_SUITE, JUNIOR_SUITE, MASTER_SUITE

Interactive Console (Main)
---------------------------
An interactive console program is provided to exercise the API. It presents a menu to add rooms/users, perform bookings, and display data.

Run using Maven (from the project root):

```powershell
mvn -DskipTests=true exec:java
```

Alternatively, package and run the jar:

```powershell
mvn -DskipTests=true package
java -cp target\HotelReservationSystem-1.0-SNAPSHOT.jar com.medev.Main
```

Menu options
- 1) Add Room — prompts for room number, room type (STANDARD_SUITE|JUNIOR_SUITE|MASTER_SUITE), price per night
- 2) Add User — prompts for user id and initial balance
- 3) Book Room — prompts for user id, room number, check-in date (yyyy-MM-dd), check-out date (yyyy-MM-dd)
- 4) List Users — shows users and balances
- 5) List Rooms & Bookings — show all rooms and bookings
- 6) Find User by ID — prompts id and prints user balance
- 0) Exit

Example interactive session (inputs shown after prompts):

- Add a room:
  - Option: 1
  - Room number: 101
  - Room type: STANDARD_SUITE
  - Price per night: 100

- Add a user:
  - Option: 2
  - User id: 1
  - Initial balance: 500

- Attempt a booking:
  - Option: 3
  - User id: 1
  - Room number: 101
  - Check-in date: 2025-12-01
  - Check-out date: 2025-12-04

Expected messages (examples):
- "Réservation réussie: Chambre 101 par Utilisateur 1 pour 3 nuits (Coût: 300)."
- "Erreur de Réservation: Solde insuffisant..."
- "Erreur de Réservation: La chambre 103 est déjà réservée durant cette période..."
- "Erreur de Réservation: Les dates sont invalides (Check-In doit être avant Check-Out)."

Testing
-------
Run unit tests (JUnit 5 is configured in `pom.xml`):

```powershell
mvn test
```

If Maven fails to download dependencies/plugins, run a forced update:

```powershell
mvn -U clean test
```

Non-interactive demo (input script)
-----------------------------------
A canned scenario can be executed non-interactively by creating a file `demo-input.txt` with the menu choices and answers in order, then running the packaged jar with input redirection.

Example `demo-input.txt` contents (lines are user inputs):
```
1
101
STANDARD_SUITE
100
2
1
500
3
1
101
2025-12-01
2025-12-04
4
5
0
```
Run it:
```powershell
mvn -DskipTests=true package
java -cp target\HotelReservationSystem-1.0-SNAPSHOT.jar com.medev.Main < demo-input.txt
```

Troubleshooting
---------------
- If Maven plugin or dependency resolution errors appear in the IDE, run `mvn test` or `mvn -U clean test` from a shell to download dependencies and update IDE indices.
- The project sets Java source level to 25 in `pom.xml`; if the local JDK does not support Java 25, change `maven.compiler.source` and `maven.compiler.target` to a supported level (for example `17`) in `pom.xml`.
- If `mvn exec:java` fails because the exec plugin is missing, package and run the jar as shown above.

Development & contribution notes
--------------------------------
- The project holds all state in-memory. There is no persistence; restarting the program resets state.
- Booking overlap logic is implemented in `Booking.overlaps(...)`. If a different overlap definition is needed, edit that method and update tests.
- Tests: add more tests under `src/test/java/com/medev/hotel` to cover corner cases.

Commit guidance
----------------
Use standard git commands to commit changes locally:

```powershell
git add .
git commit -m "Add interactive console and README; document API and run instructions"
```

Suggested follow-ups
-------------------
- Add a `demo-input.txt` file into the repository to run a canned scenario.
- Add input validation and helper menus (list available room numbers and user ids before booking).
- Lower the Java source compatibility in `pom.xml` to a more common level (e.g., 17) and ensure tests still pass.

Design Questions (Bonus)
------------------------

1) Suppose all functionality is placed inside the same service. Is this the recommended approach? Please explain.

Putting all functionality into a single giant `Service` class is generally not recommended for non-trivial systems. Reasons:

- Single Responsibility Principle (SRP): A class that manages rooms, users, bookings, printing, validation, and business rules has many responsibilities. That makes the class harder to understand, test, and evolve.
- Cohesion and readability: Smaller focused services (for example `RoomService`, `UserService`, `BookingService`) keep related behavior together and unrelated behavior separate. This improves readability and makes the code easier to navigate.
- Testability: Focused classes allow writing focused unit tests. When responsibilities are mixed, tests become harder to write and maintain because setting up state for a single unit requires more fixtures.
- Maintainability and change impact: Changes (for example adding persistence, caching, or different validation rules) become localized to the service responsible for that domain concept. A monolithic service forces many unrelated changes to be coordinated in the same place.
- Concurrency and scaling: If later introducing multi-threading, persistence, or distributed services, separation of concerns makes it easier to apply locks/transactions or split components across processes or microservices.

That said, a small monolithic `Service` class can be acceptable for demos or prototypes where adding structure would be overkill. A recommended approach is to keep services focused and, if desired, provide a facade that composes smaller services into a single entry point.

2) In this design, `setRoom(..)` does not impact previous bookings. What is another way? What is the recommended approach? Please explain and justify.

Current approach recap:
- This project stores a snapshot of the `Room` data when creating a `Booking` (the `Booking` constructor copies room attributes). That preserves historical information for existing bookings even if the canonical `Room` object changes later.

Alternative approaches and trade-offs:

A) Mutate the room in-place and retroactively affect previous bookings
- Behavior: calling `setRoom(...)` updates the `Room` instance and existing bookings reference the same mutable object, so past bookings reflect the new attributes.
- Pros: Simple implementation if bookings reference the live `Room` object.
- Cons: Breaks auditability and historical correctness: prices/type may change for past stays, making financial and reporting logic incorrect.

B) Block changes when future bookings exist or require explicit migration
- Behavior: `setRoom(...)` checks for existing (future) bookings and either rejects the change or requires an explicit migration step.
- Pros: Protects historical bookings and forces explicit decision-making.
- Cons: Introduces friction for minor updates and requires impact analysis logic.

C) Versioned rooms (immutable room versions)
- Behavior: Each change creates a new room-version object. Bookings reference the room-version they were created with; new bookings reference the latest version.
- Pros: Strong auditability and clear historical record. Supports price history queries.
- Cons: Adds complexity to the data model.

D) Snapshots (current approach) + optional price history
- Behavior: Bookings store a copy of room attributes at booking time; canonical `Room` updates affect only future bookings. Optionally maintain a price history for reporting.
- Pros: Simple and reliable for historical correctness. Easy to implement for demos and many production scenarios.
- Cons: Data duplication (intentional) to preserve immutability of historical records.


---

