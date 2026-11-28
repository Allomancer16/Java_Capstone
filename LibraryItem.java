public abstract class LibraryItem {
    private String id;
    private String title;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public abstract String getType();

    public abstract String getInventoryStatus();

    public boolean matchesSearch(String text) {
        return getTitle().toLowerCase().contains(text.toLowerCase());
    }

    public String toSearchRow() {
        return getId() + "|" + getType() + "|" + getTitle();
    }

    public String toInventoryRow() {
        return getId() + "|" + getType() + "|" + getInventoryStatus();
    }
}