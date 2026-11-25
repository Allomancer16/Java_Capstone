public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String message) {
        super(message);  // need to see if i can overload it for two different cases
    }
}