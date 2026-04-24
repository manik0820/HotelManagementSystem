# 🏨 Amber Echoes – Hotel Management System

A modern, aesthetically designed **Hotel Management System** built using **Java, JavaFX, and Maven**, following the **MVC architecture**.


## ✨ Features

### 🏨 Room Management
- Add and manage rooms
- Room status lifecycle: AVAILABLE → OCCUPIED → CLEANING → AVAILABLE
- Dynamic TableView display

### 👤 Guest Management
- Store guest details
- Map room → guest using HashMap
- Guest History tracking

### 📅 Booking System
- Book only available rooms
- Prevent double booking (synchronization)
- DatePicker for check-in & check-out

### 💳 Billing System
- Automatic bill calculation: tariff × number_of_days + amenities
- - Full invoice generation
- Booking ID based tracking

### 🧾 Invoice Features
- View full bill anytime (even during stay)
- Stored bill history
- Booking ID (B-XXX format)

### 🔍 Search Functionality
Search across:
- Guest name
- Room number
- Booking ID

### 🧵 Multithreading
- Room cleaning simulated using threads
- Status updates automatically

### 💾 Data Persistence
- Serialization (`hotel.ser`)
- Data restored on restart

---

## 🎨 UI Highlights

- 🌙 Dark themed modern UI
- 🏛️ Jaipur-inspired "Amber Echoes" branding
- 🎯 Custom fonts (Cinzel)
- ✨ Gradient + glow effects
- Responsive layout using VBox, HBox, GridPane

---

## 🛠️ Tech Stack

| Technology | Usage |
|----------|------|
| Java 26 | Core programming |
| JavaFX | UI Framework |
| FXML + Scene Builder | UI Design |
| Maven | Project management |
| CSS | Styling |
| Serialization | Data persistence |

---

## 📂 Project Structure
src/main/java/com/hotelmanagement/
│
├── model/ → Room, Guest, Bill, Enums
├── service/ → HotelManager, DataManager
├── controller/ → MainController
└── view/ → FXML UI files


---

## ▶️ How to Run

```bash
mvn clean compile
mvn javafx:run
📸 Screenshots
🏠 Dashboard
<img width="1916" height="1021" alt="image" src="https://github.com/user-attachments/assets/6f369243-5306-43f2-bdb5-35655b9e9658" />
📋 Booking System
<img width="1916" height="1010" alt="image" src="https://github.com/user-attachments/assets/2bd917bd-a52c-49bd-bca5-01fa8b56ab95" />
🧾 Invoice
<img width="725" height="792" alt="image" src="https://github.com/user-attachments/assets/4c82043a-9d41-4d09-bddd-020d6484edf0" />

