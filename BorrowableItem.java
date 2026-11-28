import java.util.*;   //REMEMBER   : null not NULL !!!!!
public abstract class BorrowableItem extends LibraryItem implements Borrowable {
    private String borrowerId;
    private List<Member> reservationQueue;  

    public BorrowableItem(String id, String title) {
        super(id, title);
        this.reservationQueue = new ArrayList<>(); //forgor this
    }

    @Override
    public boolean isOnLoan() {
        if(this.borrowerId != null) return true;
        else return false;
    }

    @Override
    public String getBorrowerId() {
        return this.borrowerId;
    }

    @Override
    public void markBorrowed(String memberId) {
        if(isOnLoan()) throw new ItemNotAvailableException(getId()+" is on loan"); // throw ItemNotAvailableException; so very wrong lol, see the declarations in the exception classes, also throw as object not variable

        else{
            this.borrowerId = memberId;
        }
    }

    @Override
    public void markReturned() {
        if(!isOnLoan()) throw new ItemNotOnLoanException(getId()+" is not on loan");

        else{
            this.borrowerId = null;
        }
    }

    @Override
    public void reserve(Member member) {
        if(!isOnLoan()) { //|| member.holdsItem(getId()) || this.reservationQueue.contains(member)){
            throw new ReservationNotAllowedException(getId()+" is available");
        }

        if(member.holdsItem(getId())) {
            throw new ReservationNotAllowedException(member.getId()+" already has "+getId());
        }

        if(this.reservationQueue.contains(member)) {
            throw new ReservationNotAllowedException(member.getId()+" already reserved "+getId());
        }
        
        reservationQueue.add(member);
    }

    @Override
    public Member pollNextEligibleMember() {
        Iterator<Member> it = reservationQueue.iterator();
        while(it.hasNext()) {
            Member m = it.next();  //Loop needed cuz : Suppose Student S1 (max 3 items) reserves Book B1 while holding 2 items. reservationQueue is [S1, S2].
            if(m.canBorrow()) {    //Before B1 is returned, S1 borrows another book, so S1 now holds 3 items (at their limit).
                it.remove();       //Now B1 is returned. If you blindly pop index 0 (S1), S1 cannot legally borrow B1 (!S1.canBorrow()), and you would also wrongly remove S1 from the queue.
                return m;
            }
            //else  doesnt need
        }
        return null;
    }

    @Override
    public String getInventoryStatus() {
        if(isOnLoan()) return "ON_LOAN|" + getBorrowerId();

        else return "AVAILABLE";
    }

    @Override
    public abstract int getFineRate();
}