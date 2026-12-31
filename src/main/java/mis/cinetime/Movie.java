package mis.cinetime;

/** 一部電影的資料，包含場次及基本票價。 */
public class Movie {
    private final String name, english, genre, rating, poster, description;
    private final int minutes, price;
    private final String[] times;

    public Movie(String name, String english, String genre, String rating, int minutes,
                 int price, String poster, String description, String... times) {
        this.name = name; this.english = english; this.genre = genre; this.rating = rating;
        this.minutes = minutes; this.price = price; this.poster = poster;
        this.description = description; this.times = times.clone();
    }
    public String getName() { return name; }
    public String getEnglish() { return english; }
    public String getGenre() { return genre; }
    public String getRating() { return rating; }
    public String getPoster() { return poster; }
    public String getDescription() { return description; }
    public int getMinutes() { return minutes; }
    public int getPrice() { return price; }
    public String[] getTimes() { return times.clone(); }
    @Override public String toString() { return name; }
}
