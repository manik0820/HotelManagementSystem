# Hotel Management System Implementation Plan

This implementation plan covers the complete development of the Java/JavaFX Hotel Management System tailored to your exact requirements.

## Architecture & Tech Stack

- **Java Version:** JDK 26
- **Build Tool:** Maven (3.9.14)
- **UI Framework:** JavaFX with FXML and CSS
- **Architecture:** Model-View-Controller (MVC)
- **Data Persistence:** Built-in Java Serialization (`hotel.ser`)

## Proposed Domain Changes

### 1. Model (Data Structures)
- **`RoomStatus` (Enum):** `AVAILABLE`, `OCCUPIED`, `CLEANING`.
- **`Amenity` (Enum):** `BREAKFAST`, `SPA`, `LAUNDRY`, `WIFI_GYM`.
- **`Room` (Abstract Class, Serializable):** 
  - Fields: `roomNumber`, `status`
  - Abstract Method: `calculateTariff(int days)`
  - Concrete Implementations: `StandardRoom`, `DeluxeRoom`, `LuxuryRoom`
- **`Guest` (Serializable):**
  - Fields: `name`, `phone`, `checkInDate`, `checkOutDate`, `List<Amenity> amenities`, `roomNumber`.
- **`Booking` (Serializable):** Links `Room` and `Guest`, handles bill logic.

### 2. Service (Business Logic & Multithreading)
- **`HotelManager`:** 
  - Singleton or main service class.
  - Collections: `ArrayList<Room>`, `HashMap<Integer, Guest>` (current bookings), `ArrayList<Guest>` (history).
  - Methods: `addRoom`, `searchCustomer`.
  - **Thread-Safety:** `bookRoom` will use `synchronized` to prevent double-booking.
- **`CleaningService`:**
  - Implements multithreading using `Task` or standard `Thread` to handle state transition: `OCCUPIED` → `CLEANING` (sleep simulation) → `AVAILABLE`.
- **`DataManager`:**
  - Handles writing and reading object streams to/from `hotel.ser`.

### 3. Controller (UI Logic)
- **`MainController`:**
  - Binds FXML data, validates inputs (Regex for alphabetic names, 10-digit phone checking, date validation).
  - Listens to TableView selections and provides dynamic filtering for customer search.
  - Orchestrates calls to `HotelManager`.

### 4. View (UI Layer)
- **`main.fxml`:** 
  - TabPane or standard layout containing sections for:
    1. **Dashboard/Search:** Search capabilities and general overview.
    2. **Room Management:** TableView of rooms and "Add Room" controls.
    3. **Booking/Guests:** Form inputs (ComboBox, DatePicker, CheckBox) and TableView of guests.
    4. **Checkout & Bill:** Displays formatted invoice output dynamically.
- **`styles.css`:** Adding a clean, modern aesthetic with styling on layout Panes (VBox, HBox, GridPane), Buttons, and Tables.

## User Review Required

> [!IMPORTANT]
> **Maven Dependencies for JavaFX**: Using JDK 26, the standard JavaFX coordinates (`org.openjfx:javafx-controls:22.0.1` etc.) will be used. Do you have a specific JavaFX version requirement, or is the latest stable version acceptable?

> [!NOTE]
> **Bill Generation UI**: The bill/invoice will be generated inside an alert dialogue box or a dedicated pop-up window within JavaFX when checking out. Let me know if you would prefer it on the main screen instead. 

## Implementation Steps

1. Configure **Maven (pom.xml)** with JavaFX dependencies and the `javafx-maven-plugin`.
2. Implement **Model classes** (`Room`, `Guest`, E-nums).
3. Implement **Service Layer** (`HotelManager`, `CleaningThread`, `DataManager`).
4. Design the **UI** (`main.fxml` and `styles.css`).
5. Wire the **Controller** (`MainController`) with validations, multi-threading logic, and table configurations.
6. Assemble the Application entry point and run basic verification tests.

## Verification Plan

- **Automated / Build Verification:** Run `mvn clean compile` to ensure no syntax or dependency issues.
- **Application Launch:** Run `mvn javafx:run` to confirm the UI boots.
- **Manual Feature Testing:** 
  - Adding a room works.
  - Adding a guest fails validation if inputs are bad (e.g. phone isn't 10 digits).
  - DatePicker prevents backward dates.
  - Successful checkout transitions room state to `CLEANING` and eventually `AVAILABLE`, freeing up the space asynchronously.
