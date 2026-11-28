public interface Borrowable {
    String getId();
    String getTitle();
    int getFineRate();
    boolean isOnLoan();
    String getBorrowerId();
    void markBorrowed(String memberId);
    void markReturned();
    void reserve(Member member);
    Member pollNextEligibleMember();
}