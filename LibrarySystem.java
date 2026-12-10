
package com.datheon.library;

import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class LibrarySystem {

    private Map<String, Book> books = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    private static final int LOAN_DAYS = 14;
    private static final double DAILY_FINE = 500.0;


    private void loadBooksFromCSV() {
        try (BufferedReader reader =
                 new BufferedReader(new FileReader("books_catalog.csv"))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length < 6) {
                    continue;
                }

                String isbn = data[0].trim();
                String title = data[1].trim();
                String author = data[2].trim();
                String genre = data[3].trim();
                int year = Integer.parseInt(data[4].trim());
                int copiesAvailable = Integer.parseInt(data[5].trim());

                Book book = new Book(
                    isbn, title, author, genre, year, copiesAvailable
                );

                books.put(isbn, book);
            }

            System.out.println("Books loaded successfully: " + books.size());

        } catch (IOException e) {
            System.out.println("Error reading books_catalog.csv: "
                               + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: year or copies_available is invalid.");
        }
    }

    private void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.printf(
            "%-15s %-30s %-25s %-15s %-6s %-8s%n",
            "ISBN", "Title", "Author", "Genre", "Year", "Copies"
        );

        System.out.println(
            "---------------------------------------------------------------------------------------------"
        );

        for (Book book : books.values()) {
            System.out.println(book);
        }
    }

    private void searchBooks() {
        System.out.println("Search by:");
        System.out.println("1. Title");
        System.out.println("2. Author");
        System.out.println("3. Available books");
        System.out.print("Enter choice: ");

        int choice = Integer.parseInt(scanner.nextLine());

        String keyword = "";

        if (choice == 1 || choice == 2) {
            System.out.print("Enter title or author: ");
            keyword = scanner.nextLine().trim().toLowerCase();
        }

        boolean found = false;

        for (Book book : books.values()) {
            boolean matches = false;

            if (choice == 1) {
                matches = book.getTitle().toLowerCase().contains(keyword);

            } else if (choice == 2) {
                matches = book.getAuthor().toLowerCase().contains(keyword);
            } else if (choice == 3) {
                matches = book.isAvailable();
            } else {
                System.out.println("Invalid choice.");
                return;
            }


            if (matches) {
                System.out.println(book);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching books found.");
        }
    }

    private void borrowBook() {
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine().trim();

        Book book = books.get(isbn);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        if (!book.isAvailable()) {
            System.out.println("No copies available.");
            return;
        }

        System.out.print("Enter member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter member name: ");
        String memberName = scanner.nextLine().trim();

        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = checkoutDate.plusDays(LOAN_DAYS);

        book.borrowCopy();
        saveBooksToCSV();

        Loan loan = new Loan(
            isbn, memberId, memberName, checkoutDate, dueDate
        );

        loans.add(loan);
        saveLoansToCSV();

        System.out.println("Book borrowed successfully!");
        System.out.println("Member: " + memberName);
        System.out.println("Checkout date: " + checkoutDate);
        System.out.println("Due date: " + dueDate);
    }

    private void returnBook() {
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine().trim();

        System.out.print("Enter member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());

        Loan foundLoan = null;

        for (Loan loan : loans) {
            if (loan.isbn.equals(isbn)
                    && loan.memberId == memberId) {
                foundLoan = loan;
                break;
            }
        }

        if (foundLoan == null) {
            System.out.println("No active loan found for this book and member.");
            return;
        }

        LocalDate returnDate = LocalDate.now();
        long daysLate = ChronoUnit.DAYS.between(
            foundLoan.dueDate, returnDate
        );

        if (daysLate < 0) {
            daysLate = 0;
        }

        double fine = daysLate * DAILY_FINE;

        Book book = books.get(isbn);
        book.returnCopy();
        saveBooksToCSV();

        loans.remove(foundLoan);
        saveLoansToCSV();

        System.out.println("Book returned successfully!");
        System.out.println("Return date: " + returnDate);
        System.out.println("Days overdue: " + daysLate);
        System.out.println("Late fee: " + fine + " RWF");
    }

    private void run() {
        loadBooksFromCSV();
        loadLoansFromCSV();

        while (true) {
            System.out.println("\n===== DIGITAL LIBRARY SYSTEM =====");
            System.out.println("1. Display all books");
            System.out.println("2. Search books");
            System.out.println("3. Borrow a book");
            System.out.println("4. Return a book");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    displayBooks();
                    break;
                case "2":
                    searchBooks();
                    break;
                case "3":
                    borrowBook();
                    break;
                case "4":
                    returnBook();
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static void main(String[] args) {
        LibrarySystem library = new LibrarySystem();
        library.run();
    }

    private static class Loan {
        private String isbn;
        private int memberId;
        private String memberName;
        private LocalDate checkoutDate;
        private LocalDate dueDate;

        public Loan(String isbn, int memberId, String memberName,
                    LocalDate checkoutDate, LocalDate dueDate) {
            this.isbn = isbn;
            this.memberId = memberId;
            this.memberName = memberName;
            this.checkoutDate = checkoutDate;
            this.dueDate = dueDate;
        }
    }


    private void saveBooksToCSV() {
        try (java.io.PrintWriter writer =
                 new java.io.PrintWriter("books_catalog.csv")) {

            writer.println(
                "isbn,title,author,genre,year,copies_available"
            );

            for (Book book : books.values()) {
                writer.printf("%s,%s,%s,%s,%d,%d%n",
                    book.getIsbn(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getGenre(),
                    book.getYear(),
                    book.getCopiesAvailable()
                );
            }

            System.out.println("Books saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    private void saveLoansToCSV() {
        try (java.io.PrintWriter writer =
                 new java.io.PrintWriter(
                     new java.io.FileWriter("loans.csv"))) {

            writer.println(
                "isbn,memberId,memberName,checkoutDate,dueDate"
            );

            for (Loan loan : loans) {
                writer.printf("%s,%d,%s,%s,%s%n",
                    loan.isbn,
                    loan.memberId,
                    loan.memberName,
                    loan.checkoutDate,
                    loan.dueDate
                );
            }

            System.out.println("Loans saved successfully.");

        } catch (IOException e) {
            System.out.println(
                "Error saving loans: " + e.getMessage()
            );
        }
    }

    private void loadLoansFromCSV() {
        java.io.File file = new java.io.File("loans.csv");

        if (!file.exists()) {
            return;
        }

        try (java.io.BufferedReader reader =
                 new java.io.BufferedReader(
                     new java.io.FileReader(file))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length < 5) {
                    continue;
                }

                String isbn = data[0].trim();
                int memberId = Integer.parseInt(data[1].trim());
                String memberName = data[2].trim();
                java.time.LocalDate checkoutDate =
                    java.time.LocalDate.parse(data[3].trim());
                java.time.LocalDate dueDate =
                    java.time.LocalDate.parse(data[4].trim());

                loans.add(new Loan(
                    isbn, memberId, memberName, checkoutDate, dueDate
                ));
            }

            System.out.println(
                "Loans loaded successfully: " + loans.size()
            );

        } catch (Exception e) {
            System.out.println(
                "Error reading loans.csv: " + e.getMessage()
            );
        }
    }
}
