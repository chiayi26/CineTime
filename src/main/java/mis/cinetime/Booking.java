package mis.cinetime;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 一筆購票訂單；票價計算與訂單資料不放在按鈕事件內。 */
public class Booking {
    public static final String[] TICKET_TYPES = {"全票", "學生票", "兒童票"};
    public static final String[] SNACK_NAMES = {"經典爆米花", "可樂", "雙人分享套餐"};
    public static final int[] SNACK_PRICES = {90, 60, 220};
    private final String id, movie, time, type;
    private final LocalDate date;
    private final List<String> seats;
    private final int ticketSubtotal, snackSubtotal, total;
    private final int[] snacks;

    public Booking(String id, Movie movie, LocalDate date, String time, String type,
                   List<String> seats, int[] snacks) {
        this.id = id; this.movie = movie.getName(); this.date = date; this.time = time;
        this.type = type; this.seats = new ArrayList<>(seats);
        Collections.sort(this.seats); this.snacks = snacks.clone();
        this.ticketSubtotal = ticketPrice(movie, type) * seats.size();
        this.snackSubtotal = snackTotal(snacks);
        this.total = ticketSubtotal + snackSubtotal;
    }
    public static int ticketPrice(Movie movie, String type) {
        switch (type) {
            case "學生票": return movie.getPrice() - 40;
            case "兒童票": return movie.getPrice() - 70;
            default: return movie.getPrice();
        }
    }
    public static int snackTotal(int[] quantities) {
        int sum = 0;
        for (int i = 0; i < SNACK_PRICES.length; i++) sum += quantities[i] * SNACK_PRICES[i];
        return sum;
    }
    public String getId() { return id; }
    public String getMovie() { return movie; }
    public LocalDate getDate() { return date; }
    public String getTime() { return time; }
    public String getType() { return type; }
    public String getSeats() { return String.join("、", seats); }
    public int getQuantity() { return seats.size(); }
    public int getTicketSubtotal() { return ticketSubtotal; }
    public int getSnackSubtotal() { return snackSubtotal; }
    public int getTotal() { return total; }
    public String getSnackText() {
        List<String> items = new ArrayList<>();
        for (int i = 0; i < snacks.length; i++) if (snacks[i] > 0) items.add(SNACK_NAMES[i] + " × " + snacks[i]);
        return items.isEmpty() ? "無" : String.join("、", items);
    }
}
