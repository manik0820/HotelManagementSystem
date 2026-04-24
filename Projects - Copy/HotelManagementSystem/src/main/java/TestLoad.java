import com.hotelmanagement.service.DataManager;
import com.hotelmanagement.service.HotelData;
import com.hotelmanagement.model.Booking;

public class TestLoad {
    public static void main(String[] args) {
        HotelData data = DataManager.loadData();
        if (data != null) {
            System.out.println("Rooms: " + data.getRooms().size());
            System.out.println("Bookings: " + data.getCurrentBookings().size());
            System.out.println("BillHistory: " + data.getBillHistory().size());
            
            double live = data.getCurrentBookings().values().stream()
                .mapToDouble(b -> {
                    // simulate what calculateBill does for live
                    return 1 * 5000; // dummy
                })
                .sum();
            System.out.println("Dummy Live: " + live);
        } else {
            System.out.println("DATA IS NULL");
        }
    }
}
