import java.io.*;
import java.util.*;

class Book implements Comparable<Book>, Serializable {
    private int bookId;
    private String title;
    private String author;
    private String category;
    private boolean isIssued;

    public Book(int bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isIssued = false;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isIssued() { return isIssued; }

    public void markAsIssued() { this.isIssued = true; }
    public void markAsReturned() { this.isIssued = false; }

    public void displayBookDetails() {
        System.out.println("Book ID: " + bookId + ", Title: " + title +
                ", Author: " + author + ", Category: " + category +
                ", Issued: " + (isIssued ? "Yes" : "No"));
    }

    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    @Override
    public String toString() {
        return bookId + "," + title + "," + author + "," + category + "," + isIssued;
    }

    public static Book fromString(String line) {
        String[] p = line.split(",");
        Book b = new Book(Integer.parseInt(p[0]), p[1], p[2], p[3]);
        if (Boolean.parseBoolean(p[4])) b.markAsIssued();
        return b;
    }
}

class Member {
    private int memberId;
    private String name;
    private String email;
    private List<Integer> issuedBooks = new ArrayList<>();

    public Member(int memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public int getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Integer> getIssuedBooks() { return issuedBooks; }

    public void addIssuedBook(int bookId) { issuedBooks.add(bookId); }
    public void returnIssuedBook(int bookId) { issuedBooks.remove(Integer.valueOf(bookId)); }

    public void displayMemberDetails() {
        System.out.println("Member ID: " + memberId + ", Name: " + name +
                ", Email: " + email + ", Issued Books: " + issuedBooks);
    }

    @Override
    public String toString() {
        return memberId + "," + name + "," + email + "," + issuedBooks.toString();
    }

    public static Member fromString(String line) {
        String[] p = line.split(",", 4);
        Member m = new Member(Integer.parseInt(p[0]), p[1], p[2]);

        String booksStr = p[3].replace("[", "").replace("]", "");
        if (!booksStr.trim().isEmpty()) {
            for (String s : booksStr.split(",")) {
                m.issuedBooks.add(Integer.parseInt(s.trim()));
            }
        }
        return m;
    }
}

class LibraryManager {
    private Map<Integer, Book> books = new HashMap<>();
    private Map<Integer, Member> members = new HashMap<>();
    private Set<String> categories = new HashSet<>();

    private final String BOOK_FILE = "books.txt";
    private final String MEMBER_FILE = "members.txt";

    public LibraryManager() {
        loadFromFile();
    }

    public void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(BOOK_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Book b = Book.fromString(line);
                books.put(b.getBookId(), b);
                categories.add(b.getCategory());
            }
        } catch (Exception e) { }

        try (BufferedReader br = new BufferedReader(new FileReader(MEMBER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Member m = Member.fromString(line);
                members.put(m.getMemberId(), m);
            }
        } catch (Exception e) { }
    }

    // ---------------- SAVE DATA -----------------
    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOK_FILE))) {
            for (Book b : books.values()) {
                bw.write(b.toString());
                bw.newLine();
            }
        } catch (Exception e) { e.printStackTrace(); }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MEMBER_FILE))) {
            for (Member m : members.values()) {
                bw.write(m.toString());
                bw.newLine();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void addBook() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt(); sc.nextLine();

        if (books.containsKey(id)) {
            System.out.println("Book ID already exists!");
            return;
        }

        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Author: ");
        String author = sc.nextLine();
        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        Book b = new Book(id, title, author, category);
        books.put(id, b);
        categories.add(category);

        saveToFile();
        System.out.println("Book added successfully.");
    }

    public void addMember() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Member ID: ");
        int id = sc.nextInt(); sc.nextLine();

        if (members.containsKey(id)) {
            System.out.println("Member ID already exists!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        if (!email.contains("@")) {
            System.out.println("Invalid email format!");
            return;
        }

        Member m = new Member(id, name, email);
        members.put(id, m);

        saveToFile();
        System.out.println("Member added successfully.");
    }

    public void issueBook() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Book ID: ");
        int bookId = sc.nextInt();

        if (!books.containsKey(bookId)) {
            System.out.println("Book not found!");
            return;
        }

        Book b = books.get(bookId);
        if (b.isIssued()) {
            System.out.println("Book already issued!");
            return;
        }

        System.out.print("Enter Member ID: ");
        int memberId = sc.nextInt();

        if (!members.containsKey(memberId)) {
            System.out.println("Member not found!");
            return;
        }

        b.markAsIssued();
        members.get(memberId).addIssuedBook(bookId);

        saveToFile();
        System.out.println("Book issued successfully.");
    }

    public void returnBook() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Book ID: ");
        int bookId = sc.nextInt();

        if (!books.containsKey(bookId)) {
            System.out.println("Book not found!");
            return;
        }

        Book b = books.get(bookId);
        if (!b.isIssued()) {
            System.out.println("Book is not issued!");
            return;
        }

        b.markAsReturned();

        for (Member m : members.values()) {
            if (m.getIssuedBooks().contains(bookId)) {
                m.returnIssuedBook(bookId);
                break;
            }
        }

        saveToFile();
        System.out.println("Book returned successfully.");
    }

    public void searchBooks() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Search by 1.Title 2.Author 3.Category");
        int ch = sc.nextInt(); sc.nextLine();

        System.out.print("Enter keyword: ");
        String key = sc.nextLine().toLowerCase();

        for (Book b : books.values()) {
            boolean match = switch (ch) {
                case 1 -> b.getTitle().toLowerCase().contains(key);
                case 2 -> b.getAuthor().toLowerCase().contains(key);
                case 3 -> b.getCategory().toLowerCase().contains(key);
                default -> false;
            };
            if (match) b.displayBookDetails();
        }
    }

    public void sortBooks() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Sort by 1.Title 2.Author 3.Category");
        int ch = sc.nextInt();

        List<Book> list = new ArrayList<>(books.values());

        switch (ch) {
            case 1 -> Collections.sort(list);
            case 2 -> list.sort(Comparator.comparing(Book::getAuthor));
            case 3 -> list.sort(Comparator.comparing(Book::getCategory));
        }

        for (Book b : list) b.displayBookDetails();
    }
}

public class LibraryApp {

    public static void main(String[] args) {
        LibraryManager manager = new LibraryManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\nWelcome to City Library Digital Management System");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Search Books");
            System.out.println("6. Sort Books");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> manager.addBook();
                case 2 -> manager.addMember();
                case 3 -> manager.issueBook();
                case 4 -> manager.returnBook();
                case 5 -> manager.searchBooks();
                case 6 -> manager.sortBooks();
                case 7 -> {
                    System.out.println("Saving data and exiting...");
                    manager.saveToFile();
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
