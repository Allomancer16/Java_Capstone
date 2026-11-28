public class Book extends BorrowableItem {
    private static final int FINE_RATE = 2;
    private String author;

    public Book(String id, String title, String author) {
        super(id,title);
        this.author = author;
    }

    public String getAuthor() {
        return this.author;
    }

    @Override
    public String getType() {
        return "BOOK";
    }

    @Override
    public int getFineRate() {
        return FINE_RATE; // no this, same across all instances
    }
}