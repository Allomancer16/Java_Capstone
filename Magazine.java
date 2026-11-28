public class Magazine extends BorrowableItem {
    private static final int FINE_RATE = 1;
    private String issue;

    public Magazine(String id, String title, String issue) {
        super(id,title);
        this.issue = issue;
    }

    public String getIssue() {
        return this.issue;
    }

    @Override
    public String getType() {
        return "MAGAZINE";
    }

    @Override
    public int getFineRate() {
        return FINE_RATE;
    }
}