import java.util.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    executeCommand(library, line);
                } catch (LibraryException e) {
                    System.out.println("ERROR " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("ERROR invalid input: " + e.getMessage());
                }
            }
        }
    }

    private static void executeCommand(Library library, String line) {
        String[] parts = line.split("\\|", -1);
        //String[] parts = line.split("\\|", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        String command = parts[0];

        int expected = switch (command) {
            case "ADD_BOOK", "ADD_MAGAZINE", "ADD_REFERENCE", "ADD_MEMBER" -> 4;
            case "BORROW", "RESERVE" -> 3;
            case "RETURN", "ADVANCE", "SEARCH", "LOANS" -> 2;
            case "OVERDUE", "INVENTORY", "EXIT" -> 1;
            default -> throw new IllegalArgumentException("Unknown command: " + command);
        };

        if (parts.length != expected) {
            throw new IllegalArgumentException(
                command + " expects " + expected + " fields, got " + parts.length
            );
        }

        switch (command) {
            case "ADD_BOOK" -> {
                library.addBook(parts[1], parts[2], parts[3]);
                System.out.println("OK");
            }
            case "ADD_MAGAZINE" -> {
                library.addMagazine(parts[1], parts[2], parts[3]);
                System.out.println("OK");
            }
            case "ADD_REFERENCE" -> {
                library.addReferenceBook(parts[1], parts[2], parts[3]);
                System.out.println("OK");
            }
            case "ADD_MEMBER" -> {
                library.addMember(parts[1], parts[2], parts[3]);
                System.out.println("OK");
            }
            case "BORROW" -> {
                int dueDay = library.borrowItem(parts[1], parts[2]);
                System.out.println("OK due on day " + dueDay);
            }
            case "RETURN" -> {
                String result = library.returnItem(parts[1]);
                System.out.println(result);
            }
            case "RESERVE" -> {
                library.reserveItem(parts[1], parts[2]);
                System.out.println("OK reserved");
            }
            case "ADVANCE" -> {
                int today = library.advanceDays(Integer.parseInt(parts[1]));
                System.out.println("OK today is day " + today);
            }
            case "SEARCH" -> printReport(library.search(parts[1]));
            case "LOANS" -> printReport(library.getMemberLoansReport(parts[1]));
            case "OVERDUE" -> printReport(library.getOverdueReport());
            case "INVENTORY" -> printReport(library.getInventoryReport());
            case "EXIT" -> {System.exit(0);}
        }
    }

    private static void printReport(List<String> rows) {
        if (rows.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (String row : rows) {
            System.out.println(row);
        }
    }
}