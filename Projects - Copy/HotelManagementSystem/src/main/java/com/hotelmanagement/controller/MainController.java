package com.hotelmanagement.controller;

import com.hotelmanagement.model.*;
import com.hotelmanagement.service.HotelManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    private HotelManager hotelManager;

    // ─── UI COMPONENTS ──────────────────────────────────────────────────
    @FXML private StackPane heroSection;
    @FXML private ImageView imgHero;
    @FXML private Label lblDashboardStatus;
    @FXML private ComboBox<String>    cmbNewRoomType;
    @FXML private TextField           txtNewRoomNumber;
    @FXML private TableView<Room>     tblRooms;
    @FXML private TilePane            tileRoomCards;

    @FXML private TextField           txtGuestName;
    @FXML private TextField           txtPhone;
    @FXML private ComboBox<String>    cmbIdType;
    @FXML private TextField           txtIdNumber;
    @FXML private TextField           txtOccupants;
    @FXML private ComboBox<String>    cmbRoomNumber;
    @FXML private DatePicker          dpCheckIn;
    @FXML private DatePicker          dpCheckOut;
    
    @FXML private CheckBox chkBreakfast, chkSpa, chkLaundry, chkWifi, 
                          chkHeritageTour, chkHeritageDining, chkHeritageCulture;

    @FXML private TextField txtDashboardSearch;
    @FXML private TextField txtSearch;
    @FXML private TableView<Booking> tblBookings;
    @FXML private TextField txtHistorySearch;
    @FXML private TableView<Booking> tblBookingHistory;
    @FXML private TextField txtBillSearch;
    @FXML private TableView<Bill> tblBillHistory;

    @FXML private Label lblTodayRevenue, lblMonthlyRevenue, lblPopularRoom, lblPopularAmenity;

    private ObservableList<Booking> currentBookingData = FXCollections.observableArrayList();
    private ObservableList<Booking> bookingHistoryData = FXCollections.observableArrayList();
    private ObservableList<Bill>    billHistoryData    = FXCollections.observableArrayList();

    private FilteredList<Booking>   filteredCurrentBookings;
    private FilteredList<Booking>   filteredBookingHistory;
    private FilteredList<Bill>      filteredBillHistory;

    // ════════════════════════════════════════════════════════════════════════════
    //  INIT
    // ════════════════════════════════════════════════════════════════════════════
    public HotelManager getHotelManager() { return hotelManager; }

    @FXML
    public void initialize() {
        hotelManager = new HotelManager();
        cmbNewRoomType.setItems(FXCollections.observableArrayList("Standard", "Deluxe", "Luxury"));
        if (cmbIdType != null) cmbIdType.setItems(FXCollections.observableArrayList("Aadhaar", "Passport"));

        setupBookingsTable();
        setupBookingHistoryTable();
        setupBillHistoryTable();

        refreshRoomsTable();
        setupRoomStatusColors();
        refreshAll();
        // INITIAL POPULATE
        updateRoomMappingDropdown();
        updateDashboard();
        loadHeroImage();

        if (heroSection != null && imgHero != null) {
            imgHero.fitWidthProperty().bind(heroSection.widthProperty());
        }

        // DYNAMICALY FILTER ROOM NUMBER BASED ON TYPE selection
        cmbNewRoomType.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) suggestRoomRange(newVal);
        });
    }

    private void loadHeroImage() {
        try {
            Image hero = new Image(getClass().getResourceAsStream("/com/hotelmanagement/willow_retreat.png"));
            if (imgHero != null) imgHero.setImage(hero);
        } catch (Exception e) {
            System.err.println("Hero image not found.");
        }
    }

    private void suggestRoomRange(String type) {
        if ("Standard".equals(type)) txtNewRoomNumber.setPromptText("101-110");
        else if ("Deluxe".equals(type)) txtNewRoomNumber.setPromptText("201-210");
        else if ("Luxury".equals(type)) txtNewRoomNumber.setPromptText("301-310");
    }

    private void updateRoomMappingDropdown() {
        String selected = cmbRoomNumber.getValue();
        List<String> options = hotelManager.getRooms().stream()
                .filter(r -> r.getStatus() == RoomStatus.AVAILABLE)
                .map(r -> r.getRoomNumber() + " (" + r.getRoomType() + ")")
                .collect(Collectors.toList());
        cmbRoomNumber.setItems(FXCollections.observableArrayList(options));
        if (selected != null && options.contains(selected)) {
            cmbRoomNumber.setValue(selected);
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    //  TABLE SETUP (WITH ID MASKING)
    private void setupRoomStatusColors() {
        if (tblRooms == null || tblRooms.getColumns().size() < 3) return;
        TableColumn<Room, RoomStatus> statusCol = (TableColumn<Room, RoomStatus>) tblRooms.getColumns().get(2);
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(RoomStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item == RoomStatus.AVAILABLE) setStyle("-fx-text-fill: #6EC1B3; -fx-font-weight: bold;");
                    else if (item == RoomStatus.OCCUPIED) setStyle("-fx-text-fill: #E74C3C; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #F39C12; -fx-font-weight: bold;");
                }
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════════════

    private void setupBookingsTable() {
        TableColumn<Booking, String> colBid = new TableColumn<>("ID");
        colBid.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colBid.setPrefWidth(90);

        TableColumn<Booking, String> colGuest = new TableColumn<>("Guest Name");
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colGuest.setPrefWidth(150);

        TableColumn<Booking, Integer> colRoom = new TableColumn<>("Room");
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoom.setPrefWidth(70);

        TableColumn<Booking, Void> colActions = new TableColumn<>("Guest Actions");
        colActions.setPrefWidth(120);
        colActions.setCellFactory(new Callback<>() {
            @Override
            public TableCell<Booking, Void> call(final TableColumn<Booking, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("View Bill");
                    {
                        btn.getStyleClass().add("primary-button");
                        btn.setStyle("-fx-font-size: 11px;");
                        btn.setOnAction(event -> {
                            Booking b = getTableView().getItems().get(getIndex());
                            Bill activeBill = hotelManager.calculateBill(b, false);
                            showAlert(Alert.AlertType.INFORMATION, "Tranquil Statement Estimate", activeBill.getFullInvoiceText());
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) setGraphic(null);
                        else setGraphic(btn);
                    }
                };
            }
        });

        TableColumn<Booking, String> colId = new TableColumn<>("Identity");
        colId.setCellValueFactory(new PropertyValueFactory<>("guestIdMasked"));
        colId.setPrefWidth(120);

        tblBookings.getColumns().setAll(colBid, colGuest, colRoom, colId, colActions);
        filteredCurrentBookings = new FilteredList<>(currentBookingData, p -> true);
        tblBookings.setItems(filteredCurrentBookings);
    }

    private void setupBookingHistoryTable() {
        TableColumn<Booking, String> colBid = new TableColumn<>("ID");
        colBid.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colBid.setPrefWidth(90);

        TableColumn<Booking, String> colName = new TableColumn<>("Guest Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colName.setPrefWidth(180);

        TableColumn<Booking, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("guestPhone"));
        colPhone.setPrefWidth(120);

        TableColumn<Booking, String> colId = new TableColumn<>("Identity");
        colId.setCellValueFactory(new PropertyValueFactory<>("guestIdMasked"));
        colId.setPrefWidth(110);

        TableColumn<Booking, Integer> colRoom = new TableColumn<>("Chamber");
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoom.setPrefWidth(80);

        TableColumn<Booking, LocalDate> colIn = new TableColumn<>("Check-In");
        colIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colIn.setPrefWidth(110);

        TableColumn<Booking, LocalDate> colOut = new TableColumn<>("Check-Out");
        colOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colOut.setPrefWidth(110);

        TableColumn<Booking, Integer> colOcc = new TableColumn<>("Occupants");
        colOcc.setCellValueFactory(new PropertyValueFactory<>("occupantCount"));
        colOcc.setPrefWidth(90);

        tblBookingHistory.getColumns().setAll(colBid, colName, colPhone, colId, colRoom, colIn, colOut, colOcc);
        filteredBookingHistory = new FilteredList<>(bookingHistoryData, p -> true);
        tblBookingHistory.setItems(filteredBookingHistory);
    }

    private void setupBillHistoryTable() {
        TableColumn<Bill, String> colBid = new TableColumn<>("ID");
        colBid.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colBid.setPrefWidth(100);

        TableColumn<Bill, String> colName = new TableColumn<>("Guest Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colName.setPrefWidth(180);

        TableColumn<Bill, Integer> colRoom = new TableColumn<>("Chamber");
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoom.setPrefWidth(80);

        TableColumn<Bill, Double> colAmount = new TableColumn<>("Amount (INR)");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colAmount.setPrefWidth(120);

        TableColumn<Bill, LocalDate> colDate = new TableColumn<>("Settlement Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colDate.setPrefWidth(130);

        TableColumn<Bill, Void> colActions = new TableColumn<>("Portal");
        colActions.setPrefWidth(120);
        colActions.setCellFactory(new Callback<>() {
            @Override
            public TableCell<Bill, Void> call(final TableColumn<Bill, Void> param) {
                return new TableCell<>() {
                    private final Button btn = new Button("Review Bill");
                    {
                        btn.getStyleClass().add("primary-button");
                        btn.setOnAction(event -> {
                            Bill bill = getTableView().getItems().get(getIndex());
                            showAlert(Alert.AlertType.INFORMATION, "Historical Archive", bill.getFullInvoiceText());
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) setGraphic(null);
                        else setGraphic(btn);
                    }
                };
            }
        });

        tblBillHistory.getColumns().setAll(colBid, colName, colRoom, colAmount, colDate, colActions);
        filteredBillHistory = new FilteredList<>(billHistoryData, p -> true);
        tblBillHistory.setItems(filteredBillHistory);
    }

    // ════════════════════════════════════════════════════════════════════════════
    //  REFRESH & ANALYTICS
    // ════════════════════════════════════════════════════════════════════════════

    private void refreshRoomsTable() {
        ObservableList<Room> items = FXCollections.observableArrayList(hotelManager.getRooms());
        tblRooms.setItems(items);
        tblRooms.refresh();
        renderRoomCards();
        updateRoomMappingDropdown();
    }

    private void refreshAll() {
        currentBookingData.setAll(hotelManager.getCurrentBookings().values());
        bookingHistoryData.setAll(hotelManager.getBookingHistory());
        billHistoryData.setAll(hotelManager.getBillHistory());
        updateDashboard();
    }

    // ════════════════════════════════════════════════════════════════════════════
    //  FUNCTIONAL ACTIONS (STRICT VALIDATION)
    // ════════════════════════════════════════════════════════════════════════════

    @FXML
    public void handleAddRoom() {
        String type = cmbNewRoomType.getValue();
        String roomNoStr = txtNewRoomNumber.getText();

        if (type == null || roomNoStr == null || roomNoStr.trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Missing Resort Data", "Please select Suite type and enter a number.");
            return;
        }

        try {
            int roomNo = Integer.parseInt(roomNoStr);
            boolean valid = false;
            if ("Standard".equals(type) && roomNo >= 101 && roomNo <= 110) valid = true;
            else if ("Deluxe".equals(type) && roomNo >= 201 && roomNo <= 210) valid = true;
            else if ("Luxury".equals(type) && roomNo >= 301 && roomNo <= 310) valid = true;

            if (!valid) {
                showAlert(Alert.AlertType.ERROR, "Mapping Violation", "Strict Range for " + type + ":\nStandard: 101-110\nDeluxe: 201-210\nLuxury: 301-310");
                return;
            }

            if (hotelManager.findRoomByNumber(roomNo) != null) {
                showAlert(Alert.AlertType.ERROR, "Duplicate Suite", "Suite No " + roomNo + " already exists.");
                return;
            }

            Room newRoom;
            if ("Standard".equals(type)) newRoom = new StandardRoom(roomNo);
            else if ("Deluxe".equals(type)) newRoom = new DeluxeRoom(roomNo);
            else newRoom = new LuxuryRoom(roomNo);

            hotelManager.addRoom(newRoom);
            refreshRoomsTable();
            txtNewRoomNumber.clear();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Your Suite (" + roomNo + ") has been added to inventory.");
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please enter a valid numeric suite number.");
        }
    }


    @FXML
    public void handleBookRoom() {
        String name = txtGuestName.getText();
        String phone = txtPhone.getText();
        String idType = cmbIdType.getValue();
        String idNo = txtIdNumber.getText();
        String occStr = txtOccupants.getText();
        String roomSel = cmbRoomNumber.getValue();
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        // 1. EMPTY FIELD VALIDATION
        if (name == null || name.isBlank() || phone == null || idType == null || idNo == null || 
            roomSel == null || checkIn == null || checkOut == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Resort Data", "Please fill all required registry fields.");
            return;
        }

        // 2. NAME VALIDATION (Alphabets and Spaces)
        if (!name.matches("[a-zA-Z ]+")) {
            showAlert(Alert.AlertType.ERROR, "Identity Violation", "Registry names must consist ONLY of letters and spaces.");
            return;
        }

        // 3. PHONE VALIDATION (Exactly 10 digits)
        if (!phone.matches("\\d{10}")) {
            showAlert(Alert.AlertType.ERROR, "Contact Error", "Registry phone must be exactly 10 digits.");
            return;
        }

        // 4. ID VALIDATION (Aadhaar/Passport)
        if ("Aadhaar".equals(idType) && !idNo.matches("\\d{12}")) {
            showAlert(Alert.AlertType.ERROR, "Aadhaar Invalid", "Aadhaar requires exactly 12 digits.");
            return;
        } else if ("Passport".equals(idType) && !idNo.matches("[a-zA-Z0-9]+")) {
            showAlert(Alert.AlertType.ERROR, "Passport Invalid", "Passport must be alphanumeric.");
            return;
        }

        // 5. DATE VALIDATION (CheckOut >= CheckIn)
        if (!checkOut.isAfter(checkIn) && !checkOut.isEqual(checkIn)) {
            showAlert(Alert.AlertType.ERROR, "Temporal Paradox", "Checkout date must be after or equal to Induction (Check-in) date.");
            return;
        }

        // 6. OCCUPANT VALIDATION (Numbers only)
        if (occStr == null || !occStr.matches("[1-9]\\d*")) {
            showAlert(Alert.AlertType.ERROR, "Capacity Error", "Occupants must be a valid number greater than 0, containing no alphabets.");
            return;
        }

        int roomNo = Integer.parseInt(roomSel.split(" ")[0]);
        Room roomToBook = hotelManager.findRoomByNumber(roomNo);

        int occupants = Integer.parseInt(occStr);

        List<Amenity> amenities = new ArrayList<>();
        if (chkBreakfast.isSelected()) amenities.add(Amenity.BREAKFAST);
        if (chkSpa.isSelected()) amenities.add(Amenity.SPA);
        if (chkLaundry.isSelected()) amenities.add(Amenity.LAUNDRY);
        if (chkWifi.isSelected()) amenities.add(Amenity.WIFI_GYM);
        if (chkHeritageTour.isSelected()) amenities.add(Amenity.HERITAGE_TOUR);
        if (chkHeritageDining.isSelected()) amenities.add(Amenity.HERITAGE_DINING);
        if (chkHeritageCulture.isSelected()) amenities.add(Amenity.CULTURAL_EVENING);

        Guest guest = new Guest(name, phone, idType, idNo);
        Booking booking = new Booking(null, guest, roomNo, checkIn, checkOut, amenities, occupants);

        if (hotelManager.bookRoom(roomToBook, booking)) {
            showAlert(Alert.AlertType.INFORMATION, "Suite Reservation Confirmed", "Your Suite has been reserved successfully. Booking ID: " + booking.getBookingId());
            refreshRoomsTable();
            refreshAll();
            clearBookingForm();
        }
    }

    @FXML
    public void handleCheckout() {
        Booking selectedBooking = tblBookings.getSelectionModel().getSelectedItem();
        if (selectedBooking == null) return;

        int roomNo = selectedBooking.getRoomNumber();
        // ASYNCHRONOUS CLEANING WITH UI REFRESH
        Bill bill = hotelManager.checkout(roomNo, () -> {
            Platform.runLater(() -> {
                if (lblDashboardStatus != null) {
                    lblDashboardStatus.setText("Resort Operations Active");
                    lblDashboardStatus.setStyle("-fx-text-fill: #FFFFFF;");
                }
                refreshRoomsTable();
                updateDashboard();
            });
        });

        if (bill != null) {
            if (lblDashboardStatus != null) {
                lblDashboardStatus.setText("Suite " + roomNo + " Under Service");
                lblDashboardStatus.setStyle("-fx-text-fill: #F39C12;");
            }
            refreshRoomsTable();
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Resort Final Settlement - Suite " + roomNo, bill.getFullInvoiceText());
        }
    }

    private void clearBookingForm() {
        txtGuestName.clear(); txtPhone.clear(); txtIdNumber.clear(); txtOccupants.clear();
        cmbRoomNumber.getSelectionModel().clearSelection();
        dpCheckIn.setValue(null); dpCheckOut.setValue(null);
        chkBreakfast.setSelected(false); chkSpa.setSelected(false);
        chkLaundry.setSelected(false); chkWifi.setSelected(false);
        chkHeritageTour.setSelected(false); chkHeritageDining.setSelected(false);
        chkHeritageCulture.setSelected(false);
    }

    // ════════════════════════════════════════════════════════════════════════════
    //  ROOM CARDS & DASHBOARD
    // ════════════════════════════════════════════════════════════════════════════

    private void updateDashboard() {
        lblTodayRevenue.setText(String.format("₹%.2f", hotelManager.calculateTodayRevenue()));
        lblMonthlyRevenue.setText(String.format("₹%.2f", hotelManager.calculateMonthlyRevenue()));
        lblPopularRoom.setText(hotelManager.getMostBookedRoomType());
        lblPopularAmenity.setText(hotelManager.getMostUsedAmenity());
    }

    private void renderRoomCards() {
        if (tileRoomCards == null) return;
        tileRoomCards.getChildren().clear();

        String dashboardQuery = (txtDashboardSearch != null) ? txtDashboardSearch.getText().toLowerCase() : "";

        for (Room room : hotelManager.getRooms()) {
            // Apply filtering logic for Royal Dashboard
            if (!dashboardQuery.isEmpty() && !String.valueOf(room.getRoomNumber()).contains(dashboardQuery)) {
                continue;
            }

            VBox card = new VBox(10);
            card.getStyleClass().add("room-card");
            card.setPrefSize(180, 160);
            card.setAlignment(Pos.CENTER);
            card.setPadding(new Insets(15));

            Label lblNo = new Label(String.valueOf(room.getRoomNumber()));
            lblNo.setStyle("-fx-font-family: 'Segoe UI', sans-serif; -fx-font-size: 32px; -fx-font-weight: bold;");

            Label lblStatus = new Label(room.getStatus().toString());
            lblStatus.getStyleClass().add("card-badge");
            if (room.getStatus() == RoomStatus.AVAILABLE) lblStatus.getStyleClass().add("badge-available");
            else if (room.getStatus() == RoomStatus.OCCUPIED) lblStatus.getStyleClass().add("badge-occupied");
            else lblStatus.getStyleClass().add("badge-cleaning");

            card.getChildren().addAll(lblNo, lblStatus);
            tileRoomCards.getChildren().add(card);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        if (content != null && content.length() > 100) {
            TextArea textArea = new TextArea(content);
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setPrefHeight(450);
            textArea.setPrefWidth(550);
            textArea.setStyle("-fx-control-inner-background: #1A1C25; -fx-text-fill: #FFFFFF; -fx-font-family: monospace; -fx-font-size: 13px;");
            alert.getDialogPane().setContent(textArea);
        } else {
            alert.setContentText(content);
        }
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/com/hotelmanagement/styles.css").toExternalForm());
        alert.showAndWait();
    }

    @FXML
    public void handleSearch() {
        applyFilter(filteredCurrentBookings, txtSearch.getText());
    }

    @FXML
    public void handleHistorySearch() {
        applyFilter(filteredBookingHistory, txtHistorySearch.getText());
    }

    @FXML
    public void handleBillSearch() {
        applyFilter(filteredBillHistory, txtBillSearch.getText());
    }

    @FXML
    public void handleDashboardSearch() {
        renderRoomCards();
    }

    private void applyFilter(FilteredList<?> filteredList, String query) {
        if (filteredList == null) return;
        if (query == null || query.isBlank()) {
            filteredList.setPredicate(null);
        } else {
            String lower = query.toLowerCase();
            if (filteredList.getSource().size() > 0 && filteredList.getSource().get(0) instanceof Booking) {
                ((FilteredList<Booking>)filteredList).setPredicate(b ->
                    b.getGuestName().toLowerCase().contains(lower) ||
                    String.valueOf(b.getRoomNumber()).contains(lower) ||
                    (b.getBookingId() != null && b.getBookingId().toLowerCase().contains(lower))
                );
            } else if (filteredList.getSource().size() > 0 && filteredList.getSource().get(0) instanceof Bill) {
                ((FilteredList<Bill>)filteredList).setPredicate(bill ->
                    bill.getGuestName().toLowerCase().contains(lower) ||
                    String.valueOf(bill.getRoomNumber()).contains(lower) ||
                    (bill.getBookingId() != null && bill.getBookingId().toLowerCase().contains(lower))
                );
            }
        }
    }

    @FXML
    public void handleSaveData() {
        hotelManager.saveData();
        showAlert(Alert.AlertType.INFORMATION, "Data Secured", "The Resort management archives have been updated successfully.");
    }
}
