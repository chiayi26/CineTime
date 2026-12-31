package mis.cinetime;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

/** 主畫面：選電影、選位、結帳和查詢訂單。所有畫面以 Java 手寫。 */
public class AppCinema extends Application {
    private final Movie[] movies = {
        new Movie("星際旅程", "BEYOND THE STARS", "科幻冒險", "普遍級", 128, 320, "stars.png", "一趟前往未知星球的旅程，揭開宇宙深處的秘密。", "11:00", "14:30", "19:30"),
        new Movie("海風來信", "LETTERS FROM THE SEA", "浪漫劇情", "普遍級", 106, 290, "sea.png", "一封漂流的信，讓兩個陌生人的人生有了交集。", "10:30", "15:20", "18:40"),
        new Movie("午夜追蹤", "MIDNIGHT TRACE", "懸疑驚悚", "輔12級", 115, 310, "night.png", "午夜的城市中，一名記者追尋一樁失蹤事件。", "13:00", "17:10", "21:00"),
        new Movie("森林奇遇", "THE SECRET FOREST", "動畫冒險", "普遍級", 94, 280, "forest.png", "勇敢的小狐狸和夥伴踏上尋找魔法森林的冒險。", "10:00", "12:40", "16:10"),
        new Movie("極速邊界", "LIMITLESS SPEED", "動作冒險", "保護級", 121, 320, "speed.png", "一位退役車手為了夢想，重返充滿挑戰的賽道。", "12:20", "16:00", "20:20"),
        new Movie("夢想之城", "CITY OF DREAMS", "音樂劇情", "普遍級", 110, 290, "dream.png", "幾位年輕人在城市的燈光下，尋找自己的舞台。", "11:40", "15:50", "19:10")
    };
    private Movie movie;
    private LocalDate date = LocalDate.now();
    private String time, ticketType = "全票";
    private final Set<String> selected = new TreeSet<>();
    // 不同電影、日期、場次，各有獨立的已售座位。
    private final Map<String, Set<String>> occupied = new HashMap<>();
    private final int[] snacks = new int[3];
    private final ObservableList<Booking> orders = FXCollections.observableArrayList();
    private final BorderPane root = new BorderPane();
    private final VBox summary = new VBox(13);
    private final VBox sidebar = new VBox(12);
    private int page = 0;
    private Stage stage;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MM/dd (EEE)", Locale.TAIWAN);

    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        root.getStyleClass().add("app-root");
        Scene scene = new Scene(root, 1200, 790);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("CineTime  |  電影售票系統");
        stage.setMinWidth(1000); stage.setMinHeight(650);
        stage.setScene(scene);
        navigate(0); stage.show();
    }
    public static void main(String[] args) { launch(args); }

    private Label label(String text, String style) {
        Label l = new Label(text); if (style != null) l.getStyleClass().add(style); return l;
    }
    private Button button(String text, String style, Runnable action) {
        Button b = new Button(text); if (style != null) b.getStyleClass().add(style);
        b.setOnAction(e -> action.run()); return b;
    }
    private Region spacer() { Region r = new Region(); VBox.setVgrow(r, Priority.ALWAYS); return r; }
    private Region hspace() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }
    private Separator line() { return new Separator(); }
    private ImageView poster(Movie m, double w, double h) {
        ImageView iv = new ImageView(new Image(getClass().getResourceAsStream("/images/" + m.getPoster())));
        iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(false); return iv;
    }
    private void navigate(int target) {
        if (target == 1 && movie == null) { warn("請先選擇電影。"); return; }
        if (target == 2 && (movie == null || time == null || selected.isEmpty())) {
            warn("請先選擇電影、場次與至少一個座位。"); return;
        }
        page = target; renderSidebar();
        VBox content;
        if (page == 0) content = moviePage();
        else if (page == 1) content = seatPage();
        else if (page == 2) content = checkoutPage();
        else content = historyPage();
        ScrollPane scroll = new ScrollPane(content); scroll.setFitToWidth(true); scroll.getStyleClass().add("content-scroll");
        root.setLeft(sidebar); root.setCenter(scroll);
        if (page == 3) root.setRight(null);
        else { root.setRight(summary); updateSummary(); }
    }
    private void renderSidebar() {
        sidebar.getChildren().clear(); sidebar.getStyleClass().setAll("sidebar"); sidebar.setPrefWidth(174);
        Label logo = label("CineTime", "logo"); Label sub = label("MOVIE EXPERIENCE", "eyebrow");
        sidebar.getChildren().addAll(logo, sub, line(), label("購票流程", "muted"));
        String[] names = {"01   選擇電影", "02   場次與座位", "03   確認訂單", "     訂單紀錄"};
        for (int i = 0; i < names.length; i++) {
            final int index = i; Button b = button(names[i], i == page ? "nav-active" : "nav", () -> navigate(index));
            b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT); sidebar.getChildren().add(b);
        }
        sidebar.getChildren().addAll(spacer(), label("CINEMA / 01", "eyebrow"), label("模擬售票 · 本機操作", "muted"));
    }
    private VBox content(String kicker, String title, String desc) {
        VBox v = new VBox(15); v.getStyleClass().add("content");
        Label d = label(desc, "muted"); d.setWrapText(true);
        v.getChildren().addAll(label(kicker, "eyebrow"), label(title, "page-title"), d); return v;
    }
    private VBox moviePage() {
        VBox v = content("NOW SHOWING  /  01", "現正熱映", "選擇一部電影，開始你的大銀幕之旅。所有電影與場次皆為模擬資料。");
        TextField search = new TextField(); search.setPromptText("搜尋電影名稱或類型");
        ComboBox<String> genre = new ComboBox<>(FXCollections.observableArrayList("全部類型", "科幻冒險", "浪漫劇情", "懸疑驚悚", "動畫冒險", "動作冒險", "音樂劇情")); genre.setValue("全部類型");
        HBox filters = new HBox(10, search, genre); HBox.setHgrow(search, Priority.ALWAYS);
        TilePane tiles = new TilePane(14, 14); tiles.setPrefColumns(3); tiles.setAlignment(Pos.TOP_LEFT);
        Runnable refresh = () -> {
            tiles.getChildren().clear(); String term = search.getText().strip().toLowerCase(Locale.ROOT);
            for (Movie m : movies) {
                if (!(genre.getValue().equals("全部類型") || genre.getValue().equals(m.getGenre()))) continue;
                if (!(m.getName()+m.getEnglish()+m.getGenre()).toLowerCase(Locale.ROOT).contains(term)) continue;
                VBox card = new VBox(7); card.getStyleClass().addAll("movie-card"); card.setPrefWidth(204); card.setMaxWidth(204);
                if (m == movie) card.getStyleClass().add("movie-selected");
                Label desc = label(m.getDescription(), "muted"); desc.setWrapText(true); desc.setMinHeight(40);
                Button choose = button("選擇電影  →", "primary", () -> { if (movie != m) { movie = m; time = null; ticketType = "全票"; selected.clear(); Arrays.fill(snacks, 0); } navigate(1); });
                choose.setMaxWidth(Double.MAX_VALUE);
                card.getChildren().addAll(poster(m, 180, 202), label(m.getName(), "card-title"), label(m.getGenre()+" · "+m.getMinutes()+" 分鐘 · "+m.getRating(), "small"), desc, label("NT$ " + m.getPrice()+" 起（全票）", "gold"), choose);
                tiles.getChildren().add(card);
            }
            if (tiles.getChildren().isEmpty()) tiles.getChildren().add(label("找不到符合的電影。", "muted"));
        };
        search.textProperty().addListener((obs,a,b) -> refresh.run()); genre.setOnAction(e -> refresh.run()); refresh.run();
        v.getChildren().addAll(filters, tiles); return v;
    }
    private String showKey() { return movie.getEnglish()+"|"+date+"|"+time; }
    private Set<String> soldSeats() {
        return occupied.computeIfAbsent(showKey(), key -> {
            Set<String> set = new HashSet<>(); Random random = new Random(key.hashCode());
            while (set.size() < 9) set.add(""+(char)('A'+random.nextInt(6))+(1+random.nextInt(8)));
            return set;
        });
    }
    private VBox seatPage() {
        VBox v = content("YOUR SHOWTIME  /  02", "選擇場次與座位", movie.getName()+"  ·  "+movie.getGenre()+"  ·  "+movie.getMinutes()+" 分鐘");
        FlowPane days = new FlowPane(8, 8);
        ToggleGroup dayGroup = new ToggleGroup();
        for (int i=0;i<7;i++) {
            LocalDate d = LocalDate.now().plusDays(i);
            ToggleButton b = new ToggleButton(d.format(dateFormat)); b.setToggleGroup(dayGroup); b.setSelected(d.equals(date));
            b.setOnAction(e -> { if (!date.equals(d)) { date=d; time=null; selected.clear(); } navigate(1); }); days.getChildren().add(b);
        }
        HBox times = new HBox(9); ToggleGroup timeGroup = new ToggleGroup();
        for (String t : movie.getTimes()) {
            ToggleButton b = new ToggleButton(t); b.setToggleGroup(timeGroup); b.setSelected(t.equals(time));
            b.setOnAction(e -> { if (!t.equals(time)) { time=t; selected.clear(); } navigate(1); }); times.getChildren().add(b);
        }
        v.getChildren().addAll(label("選擇日期", "section-title"), days, label("選擇場次", "section-title"), times);
        if (time == null) { v.getChildren().add(label("選擇一個場次後即可選位。", "muted")); return v; }
        VBox theatre = new VBox(13); theatre.getStyleClass().add("panel"); theatre.setAlignment(Pos.CENTER);
        Label screen = label("S C R E E N   /   銀幕", "screen"); screen.setMaxWidth(Double.MAX_VALUE); screen.setAlignment(Pos.CENTER);
        GridPane grid = new GridPane(); grid.setHgap(6); grid.setVgap(8); grid.setAlignment(Pos.CENTER);
        Set<String> sold = soldSeats();
        for (int r=0;r<6;r++) {
            grid.add(label(String.valueOf((char)('A'+r)), "muted"), 0, r);
            for (int c=1;c<=8;c++) {
                String seat = ""+(char)('A'+r)+c;
                Button b = new Button(seat); b.setPrefSize(39,35); b.getStyleClass().add("seat");
                b.setDisable(sold.contains(seat));
                if (sold.contains(seat)) b.getStyleClass().add("seat-sold");
                else if (selected.contains(seat)) b.getStyleClass().add("seat-selected");
                b.setOnAction(e -> {
                    if (selected.contains(seat)) { selected.remove(seat); b.getStyleClass().remove("seat-selected"); }
                    else if (selected.size() >= 8) { warn("每筆訂單最多 8 張票。"); return; }
                    else { selected.add(seat); b.getStyleClass().add("seat-selected"); }
                    updateSummary();
                });
                grid.add(b, c+(c>4?1:0), r);
            }
        }
        Region aisle = new Region(); aisle.setMinWidth(14); grid.add(aisle,5,0);
        HBox legend = new HBox(16, legend("可選座位","seat"), legend("已選座位","seat-selected"), legend("已售出","seat-sold")); legend.setAlignment(Pos.CENTER);
        theatre.getChildren().addAll(screen, grid, legend, label("每筆訂單最多 8 張票。", "small"));
        v.getChildren().add(theatre); return v;
    }
    private HBox legend(String text, String css) { Region swatch = new Region(); swatch.setPrefSize(16,16); swatch.getStyleClass().addAll("seat", css); HBox h = new HBox(6,swatch,label(text,"small")); h.setAlignment(Pos.CENTER); return h; }
    private VBox checkoutPage() {
        VBox v = content("FINAL DETAILS  /  03", "確認票種與餐飲", "選擇票種或加購餐飲，確認右側金額後即可完成模擬購票。");
        VBox tickets = new VBox(12); tickets.getStyleClass().add("panel"); tickets.getChildren().add(label("票種選擇", "section-title"));
        ToggleGroup g = new ToggleGroup();
        for (String type : Booking.TICKET_TYPES) {
            RadioButton rb = new RadioButton(type+"   NT$ "+Booking.ticketPrice(movie,type)+" / 張"); rb.setToggleGroup(g); rb.setSelected(type.equals(ticketType));
            rb.setOnAction(e -> { ticketType=type; updateSummary(); }); tickets.getChildren().add(rb);
        }
        Label note = label("同筆訂單的座位使用同一票種；優惠票為模擬設定。", "small"); note.setWrapText(true); tickets.getChildren().add(note);
        VBox food = new VBox(12); food.getStyleClass().add("panel"); food.getChildren().add(label("餐飲加購", "section-title"));
        for (int i=0;i<snacks.length;i++) {
            int index=i; Label count = label(Integer.toString(snacks[i]), "section-title");
            Button minus = button("−", "secondary", () -> { if(snacks[index]>0) snacks[index]--; count.setText(""+snacks[index]); updateSummary(); });
            Button plus = button("+", "secondary", () -> { if(snacks[index]<10) snacks[index]++; else { warn("每種餐飲最多 10 份。"); return; } count.setText(""+snacks[index]); updateSummary(); });
            VBox names = new VBox(4,label(Booking.SNACK_NAMES[i],"card-title"),label("NT$ "+Booking.SNACK_PRICES[i],"gold"));
            HBox row = new HBox(12,names,hspace(),minus,count,plus); row.setAlignment(Pos.CENTER_LEFT); food.getChildren().add(row);
        }
        v.getChildren().addAll(tickets,food,label("本系統不進行真實付款。", "muted")); return v;
    }
    private HBox summaryRow(String title, String value) { Label r=label(value,"summary-value"); r.setWrapText(true); r.setMaxWidth(145); HBox h=new HBox(8,label(title,"muted"),hspace(),r); h.setAlignment(Pos.CENTER_LEFT); return h; }
    private void updateSummary() {
        summary.getChildren().clear(); summary.getStyleClass().setAll("summary"); summary.setPrefWidth(278); summary.setMinWidth(245);
        summary.getChildren().addAll(label("YOUR BOOKING", "eyebrow"),label("訂單明細", "section-title"),line());
        if (movie == null) summary.getChildren().add(label("尚未選擇電影", "muted"));
        else {
            VBox info = new VBox(6,label(movie.getName(),"card-title"),label(movie.getGenre(),"small"),label(movie.getMinutes()+" 分鐘", "small"));
            HBox m = new HBox(10,poster(movie,62,85),info); m.setAlignment(Pos.CENTER_LEFT); summary.getChildren().add(m);
        }
        summary.getChildren().addAll(summaryRow("日期",date.format(dateFormat)),summaryRow("場次",time==null?"未選擇":time),summaryRow("座位",selected.isEmpty()?"未選擇":String.join("、",selected)),summaryRow("票種",ticketType),summaryRow("票數",selected.size()+" 張"),line());
        int ticket = movie==null?0:Booking.ticketPrice(movie,ticketType)*selected.size();
        int food=Booking.snackTotal(snacks);
        summary.getChildren().addAll(summaryRow("電影票", "NT$ "+ticket),summaryRow("餐飲", "NT$ "+food),line(),label("應付總額", "muted"),label("NT$ "+(ticket+food),"total"));
        if(page==0) summary.getChildren().add(label("請從電影總覽開始購票。","small"));
        if(page==1 || page==2) {
            Button next=button(page==1?"下一步：票種與餐飲":"確認購票", "primary", () -> { if(page==1) navigate(2); else confirm(); }); next.setMaxWidth(Double.MAX_VALUE);
            Button back=button(page==1?"返回電影總覽":"返回座位選擇","secondary",() -> navigate(page-1)); back.setMaxWidth(Double.MAX_VALUE); summary.getChildren().addAll(next,back);
        }
    }
    private void confirm() {
        if(movie==null||time==null||selected.isEmpty()){warn("請選擇至少一個座位。");return;}
        Set<String> sold=soldSeats();
        if(!Collections.disjoint(sold,selected)){warn("部分座位已售出，請重新選位。");selected.clear();navigate(1);return;}
        Alert alert=new Alert(Alert.AlertType.CONFIRMATION,"確認這筆模擬購票訂單？",ButtonType.OK,ButtonType.CANCEL); alert.initOwner(stage); alert.setHeaderText("確認購票");
        if(alert.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
        String id="CT-"+String.format("%04d",orders.size()+1);
        Booking order=new Booking(id,movie,date,time,ticketType,new ArrayList<>(selected),snacks);
        sold.addAll(selected); orders.add(0,order); showTicket(order);
        movie=null; date=LocalDate.now(); time=null; ticketType="全票"; selected.clear(); Arrays.fill(snacks,0); navigate(3);
    }
    private void showTicket(Booking b) {
        Dialog<Void> dialog = new Dialog<>(); dialog.initOwner(stage); dialog.setTitle("CineTime 電子票券");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("ticket-dialog");
        VBox card=new VBox(12,label("CINETIME   /   E-TICKET","eyebrow"),label(b.getMovie(),"page-title"),label(b.getId(),"gold"),line(),summaryRow("日期",b.getDate().toString()),summaryRow("場次",b.getTime()),summaryRow("座位",b.getSeats()),summaryRow("票種",b.getType()+" × "+b.getQuantity()),summaryRow("餐飲",b.getSnackText()),line(),label("NT$ "+b.getTotal(),"total"),label("模擬電子票券 · 非真實入場憑證","small"));
        card.setPadding(new Insets(20)); card.setPrefWidth(385); dialog.getDialogPane().setContent(card); dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE); dialog.showAndWait();
    }
    private TableColumn<Booking,String> column(String name,Function<Booking,String> get,double width) {
        TableColumn<Booking,String> c=new TableColumn<>(name); c.setPrefWidth(width); c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(get.apply(cell.getValue()))); return c;
    }
    private VBox historyPage() {
        VBox v=content("BOOKING HISTORY  /  04","歷史訂單","本次程式執行期間的購票紀錄；可重新查看電子票券。");
        int revenue=orders.stream().mapToInt(Booking::getTotal).sum();
        int count=orders.stream().mapToInt(Booking::getQuantity).sum();
        HBox stats=new HBox(12);
        for(String[] item:new String[][]{{"已完成訂單",""+orders.size()},{"售出票數",""+count},{"模擬營業額","NT$ "+revenue}}){VBox card=new VBox(8,label(item[0],"muted"),label(item[1],"total"));card.getStyleClass().add("panel");card.setMaxWidth(Double.MAX_VALUE);HBox.setHgrow(card,Priority.ALWAYS);stats.getChildren().add(card);}
        TableView<Booking> table=new TableView<>(orders); table.setPlaceholder(label("目前尚無訂單。","muted"));
        table.getColumns().addAll(column("訂單編號",Booking::getId,100),column("電影",Booking::getMovie,145),column("日期",b->b.getDate().toString(),110),column("場次",Booking::getTime,75),column("座位",Booking::getSeats,180),column("票種",Booking::getType,90),column("總金額",b->"NT$ "+b.getTotal(),100));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);table.setPrefHeight(385);
        Button view=button("查看電子票券","secondary",()->{Booking b=table.getSelectionModel().getSelectedItem();if(b==null)warn("請先選擇一筆訂單。");else showTicket(b);});
        Button start=button("新增購票  →","primary",()->navigate(0)); HBox actions=new HBox(10,view,hspace(),start); v.getChildren().addAll(stats,table,actions); return v;
    }
    private void warn(String message) { Alert a=new Alert(Alert.AlertType.WARNING,message,ButtonType.OK);a.initOwner(stage);a.setTitle("CineTime 提醒");a.setHeaderText("請確認操作");a.showAndWait(); }
}
