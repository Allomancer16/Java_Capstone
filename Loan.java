public class Loan {
    private Borrowable item;
    private int borrowDay;
    private int dueDay;

    public Loan(Borrowable item, int borrowDay, int dueDay) {
        this.item = item;
        this.borrowDay = borrowDay;
        this.dueDay = dueDay;
    }

    public Borrowable getItem() {
        return this.item;
    }

    public int getBorrowDay() {
        return this.borrowDay;
    }

    public int getDueDay() {
        return this.dueDay;
    }

    public boolean isOverdue(int today) {
        if(today > getDueDay()) return true;
        else return false;
    }

    public int getDaysLate(int today) {
        if(isOverdue(today)) {
            return today - getDueDay();
        }
        else return 0;
    }

    public int calculateFine(int today) {
        return getDaysLate(today) * getItem().getFineRate();
    }

    public String toLoanRow() {
        return getItem().getId()+"|"+getItem().getTitle()+"|"+getDueDay();
    }

    public String toOverdueRow(String memberId, int today) {
        return getItem().getId()+"|"+memberId+"|"+getDaysLate(today)+"|"+calculateFine(today);
    }
}