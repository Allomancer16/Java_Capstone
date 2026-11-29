import java.util.*;
public class Library {
    private Map<String, LibraryItem> items;
    private Map<String, Member> members;
    private int currentDay;

    public Library() {
        this.items = new HashMap<>();
        this.members = new HashMap<>();
        this.currentDay = 0;
    }

    public int getCurrentDay() {
        return this.currentDay;
    }

    public void addBook(String id, String title, String author) {
        Book book = new Book(id,title,author);
        this.items.put(id,book);
    }

    public void addMagazine(String id, String title, String issue) {
        Magazine magz = new Magazine(id,title,issue);
        this.items.put(id,magz);
    }

    public void addReferenceBook(String id, String title, String author) {
        ReferenceBook refbook = new ReferenceBook(id,title,author);
        this.items.put(id,refbook);
    }

    public void addMember(String id, String name, String type){
        Member member = switch (type) {    // if else is dum, cant do this for items as refbook not borrowable(i think)
            case "STUDENT" -> new Student(id,name);  
            case "STAFF" -> new Staff(id,name);
            case "FACULTY" -> new Faculty(id,name);
            default -> throw new IllegalArgumentException("Unknown member type: " + type);
        };

        this.members.put(id,member);
    }

    public LibraryItem getItem(String itemId) {
        LibraryItem item = items.get(itemId);
        if(item == null){
            throw new ItemNotFoundException(itemId);
        }
        return item;
    }

    private Borrowable getBorrowableItem(String itemId) {
        LibraryItem item = getItem(itemId);                //LibraryItem item = items.get(itemId);  dumb, if item = null, itll never be instanceof Borrowable, use getItem()
        if(!(item instanceof Borrowable)){
            throw new ItemNotAvailableException(itemId+" cannot be borrowed");  //this should not be thrown for returnItem, correct for borrow and reserve 
        }
        /* if((item instanceof Borrowable) && !item.isOnLoan()) {
            throw new ItemNotOnLoanException(itemId);                      //wrong
        } */ 
        return (Borrowable)item; // remember to cast before returning
    }

    public Member getMember(String memberId) {
        Member member = members.get(memberId);
        if(member == null){
            throw new MemberNotFoundException(memberId);
        }
        return member;
    }

    public int borrowItem(String memberId, String itemId) {
        Member member = getMember(memberId);
        Borrowable item = getBorrowableItem(itemId);

        member.ensureCanBorrow(); //checks capacity

        item.markBorrowed(memberId);

        int dueDay = this.currentDay + member.getLoanPeriod();

        Loan loan = new Loan(item, this.currentDay, dueDay);
        member.addLoan(loan);

        return dueDay;
    }

    public String returnItem(String itemId) {
        LibraryItem raw = getItem(itemId);  //item = getBorrowableItem(itemId);
        if(!(raw instanceof Borrowable)) {
            throw new ItemNotAvailableException(itemId+" cannot be borrowed");
        }

        Borrowable item = (Borrowable) raw;

        if(!item.isOnLoan()){
            throw new ItemNotOnLoanException(itemId);
        }
        Member member = getMember(item.getBorrowerId());
        Loan loan = member.removeLoanByItemId(itemId);  //loan alr declared here
        int amount = loan.calculateFine(this.currentDay);
        item.markReturned();

        Member next = item.pollNextEligibleMember();
        if(next == null) {
            return "OK fine " + amount;
        }
        else {
            item.markBorrowed(next.getId());
            int dueDay = this.currentDay + next.getLoanPeriod();
            Loan newloan = new Loan(item, this.currentDay, dueDay);          //Loan loan = new Loan(item, this.currentDay, dueDay); will give error, as loan already declared in same scope above, be careful
            next.addLoan(newloan);

            return "OK fine " + amount + ", issued to " + next.getId() + " due on day " + dueDay;
        }
    }

    public void reserveItem(String memberId, String itemId) {
        Member member = getMember(memberId);
        Borrowable item = getBorrowableItem(itemId);
        item.reserve(member);
    }

    public int advanceDays(int days){
        if(days > 0){
            this.currentDay += days;
            return this.currentDay;
        }
        else throw new IllegalArgumentException();
    }

    public List<String> search(String text) {
        return this.items.values().stream()
                             .filter(item -> item.matchesSearch(text))
                             .sorted(Comparator.comparing(LibraryItem::getTitle))
                             .map(LibraryItem::toSearchRow)
                             .toList();                                                  //holy larp, also vv imp
    }

    public List<String> getMemberLoansReport(String memberId) {
        Member member = getMember(memberId);

        return member.getCurrentLoans().stream()
                                       .sorted(Comparator.comparingInt(Loan::getDueDay)
                                                         .thenComparing(l -> l.getItem().getId()))
                                       .map(Loan::toLoanRow)
                                       .toList();                    //or .collect(Collectors.toList())
    }

    /* public List<String> getOverdueReport() {
        return this.members.values().stream()                                             //Map.values()  -> method, dont forget ()
                                  .flatMap(m -> m.getCurrentLoans().stream())                                  // fuked up here, flatMap as given here will lose the id's
                                  .filter(l -> l.isOverdue(currentDay))                                        // need to see this in more detail
                                  .sorted(Comparator.comparingInt(l -> l.getDaysLate(this.currentDay))
                                                    .reversed()                                 // most days late(descending)
                                                    .thenComparing(l -> l.getItem().getId()))
                                  .map(Loan::toOverdueRow)
                                  .toList();
    } */

    public List<String> getOverdueReport() {
        return this.members.values().stream()                                            
                                  .flatMap(m -> m.getCurrentLoans().stream().map(l -> Map.entry(m,l)))                                  
                                  .filter(entry -> entry.getValue().isOverdue(currentDay))                                      //getValue() -> l, getKey() -> m 
                                  .sorted(Comparator.comparingInt((Map.Entry<Member,Loan> entry) -> entry.getValue().getDaysLate(this.currentDay))
                                                    .reversed()                                 // most days late(descending)
                                                    .thenComparing((Map.Entry<Member,Loan> entry) -> entry.getValue().getItem().getId()))
                                  .map(entry -> entry.getValue().toOverdueRow(entry.getKey().getId(), this.currentDay))
                                  .toList();
    }

    public List<String> getInventoryReport() {
        return this.items.values().stream()
                                  .sorted(Comparator.comparing(LibraryItem::getId))
                                  .map(LibraryItem::toInventoryRow)
                                  .toList();
    }
}