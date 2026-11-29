import java.util.*;
public abstract class Member {
    private String id;
    private String name;
    private List<Loan> currentLoans;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
        this.currentLoans = new ArrayList<>();
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public List<Loan> getCurrentLoans() {
        return this.currentLoans;
    }

    public abstract int getMaxItems();

    public abstract int getLoanPeriod();

    public boolean canBorrow() {
        if(this.currentLoans.size() >= getMaxItems()) return false;

        else return true;
    }

    public void ensureCanBorrow() {
        if(!canBorrow()) throw new BorrowLimitExceededException(getId(),getMaxItems());
    }

    public boolean holdsItem(String itemId) {
        boolean result = this.currentLoans.stream()
                                          .anyMatch(l -> l.getItem().getId().equals(itemId));

        return result;  
    }

    public Loan findLoanByItemId(String itemId) {
        Loan result = this.currentLoans.stream()
                                       .filter(l -> l.getItem().getId().equals(itemId))
                                       .findFirst()
                                       .orElse(null);  // filters to find first occurrence of object matching the conditions or returns null

        return result;

    }

    public void addLoan(Loan loan) {
        this.currentLoans.add(loan);
    }

    public Loan removeLoanByItemId(String itemId) {
        Loan loan = findLoanByItemId(itemId);
        if(loan == null) throw new ItemNotFoundException(itemId);
        this.currentLoans.remove(loan);  // does nothing if loan = null // this.currentLoans.removeIf(l -> l.getItem().getId().equals(itemId)); redundant
        return loan;
    }
}