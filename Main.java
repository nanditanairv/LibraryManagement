
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Main {

    static Library library = new Library();
    static Path webFolder = Paths.get("web").toAbsolutePath().normalize();

    public static void main(String[] args) throws Exception {

       int port = Integer.parseInt(
    System.getenv().getOrDefault("PORT", "8080")
);

HttpServer server = HttpServer.create(
    new InetSocketAddress("0.0.0.0", port), 0
);

        server.createContext("/", Main::handleRequest);

        server.start();

        System.out.println("Library Management System started!");
        System.out.println("Open http://localhost:8080 in your browser.");
    }

    // Handle website and API requests
    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {

            // API: Get all books
            if (path.equals("/api/books") && method.equals("GET")) {
                send(exchange, 200, booksJSON());
            }

            // API: Search book
            else if (path.startsWith("/api/books/")
                    && method.equals("GET")) {

                int id = Integer.parseInt(
                    path.substring("/api/books/".length())
                );

                Book book = library.searchBook(id);

                if (book == null) {
                    send(exchange, 404,
                        "{\"error\":\"Book not found!\"}");
                } else {
                    send(exchange, 200, bookJSON(book));
                }
            }

            // API: Get all members
            else if (path.equals("/api/members")
                    && method.equals("GET")) {
                send(exchange, 200, membersJSON());
            }

            // API: Get issue records
            else if (path.equals("/api/issues")
                    && method.equals("GET")) {
                send(exchange, 200, issuesJSON());
            }

            // API: Add book
            else if (path.equals("/api/books")
                    && method.equals("POST")) {

                Map<String, String> data = readForm(exchange);

                int id = Integer.parseInt(data.get("id"));

                String title = data.get("title");
                String author = data.get("author");

                if (id <= 0 || title == null || title.isBlank()
                        || author == null || author.isBlank()) {
                    throw new IllegalArgumentException(
                        "Enter valid book details!"
                    );
                }

                library.addBook(new Book(id, title, author));

                send(exchange, 200, "{\"message\":\"Book added!\"}");
            }

            // API: Register member
            else if (path.equals("/api/members")
                    && method.equals("POST")) {

                Map<String, String> data = readForm(exchange);

                int id = Integer.parseInt(data.get("id"));

                String name = data.get("name");
                String phone = data.get("phone");

                if (id <= 0 || name == null || name.isBlank()
                        || phone == null || phone.isBlank()) {
                    throw new IllegalArgumentException(
                        "Enter valid member details!"
                    );
                }

                library.registerMember(
                    new Member(id, name, phone)
                );

                send(exchange, 200,
                    "{\"message\":\"Member registered!\"}");
            }

            // API: Issue book
            else if (path.equals("/api/issue")
                    && method.equals("POST")) {

                Map<String, String> data = readForm(exchange);

                int bookId = Integer.parseInt(data.get("bookId"));
                int memberId = Integer.parseInt(data.get("memberId"));

                library.issueBook(bookId, memberId);

                send(exchange, 200,
                    "{\"message\":\"Book issued successfully!\"}");
            }

            // API: Return book
            else if (path.equals("/api/return")
                    && method.equals("POST")) {

                Map<String, String> data = readForm(exchange);

                int bookId = Integer.parseInt(data.get("bookId"));

                double fine = library.returnBook(bookId);

                send(exchange, 200,
                    "{\"message\":\"Book returned!\",\"fine\":"
                    + fine + "}");
            }

            // Display HTML, CSS and JavaScript files
            else if (method.equals("GET")) {
                serveFile(exchange, path);
            }

            else {
                send(exchange, 405,
                    "{\"error\":\"Method not allowed!\"}");
            }

        } catch (NumberFormatException e) {

            send(exchange, 400,
                "{\"error\":\"Please enter valid numeric IDs!\"}");

        } catch (IllegalArgumentException | IllegalStateException e) {

            send(exchange, 400,
                "{\"error\":\"" + escapeJSON(e.getMessage()) + "\"}");

        } catch (Exception e) {

            e.printStackTrace();

            send(exchange, 500,
                "{\"error\":\"Server error occurred!\"}");
        }
    }

    // Read form information
    private static Map<String, String> readForm(
            HttpExchange exchange) throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            data.put(key, value);
        }

        return data;
    }

    // Convert books to JSON
    private static String booksJSON() {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < library.getBooks().size(); i++) {

            if (i > 0) json.append(",");

            json.append(bookJSON(library.getBooks().get(i)));
        }

        return json.append("]").toString();
    }

    private static String bookJSON(Book b) {

        return "{\"id\":" + b.getBookId()
            + ",\"title\":\"" + escapeJSON(b.getTitle())
            + "\",\"author\":\"" + escapeJSON(b.getAuthor())
            + "\",\"available\":" + b.isAvailable() + "}";
    }

    // Convert members to JSON
    private static String membersJSON() {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < library.getMembers().size(); i++) {

            if (i > 0) json.append(",");

            Member m = library.getMembers().get(i);

            json.append("{\"id\":").append(m.getMemberId())
                .append(",\"name\":\"")
                .append(escapeJSON(m.getName()))
                .append("\",\"phone\":\"")
                .append(escapeJSON(m.getPhone()))
                .append("\"}");
        }

        return json.append("]").toString();
    }

    // Convert issue records to JSON
    private static String issuesJSON() {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < library.getRecords().size(); i++) {

            if (i > 0) json.append(",");

            IssueRecord r = library.getRecords().get(i);

            json.append("{\"bookId\":")
                .append(r.getBook().getBookId())
                .append(",\"bookTitle\":\"")
                .append(escapeJSON(r.getBook().getTitle()))
                .append("\",\"memberName\":\"")
                .append(escapeJSON(r.getMember().getName()))
                .append("\",\"issueDate\":\"")
                .append(r.getIssueDate())
                .append("\",\"dueDate\":\"")
                .append(r.getDueDate())
                .append("\",\"returned\":")
                .append(r.isReturned())
                .append("}");
        }

        return json.append("]").toString();
    }

    // Escape special characters in JSON text
    private static String escapeJSON(String value) {

        if (value == null) return "";

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    // Send response to browser
    private static void send(
            HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
            "Cache-Control", "no-store"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Serve HTML, CSS and JavaScript
    private static void serveFile(
            HttpExchange exchange, String path) throws IOException {

        if (path.equals("/")) {
            path = "/index.html";
        }

        Path file = webFolder.resolve(
            path.substring(1)
        ).normalize();

        if (!file.startsWith(webFolder) || !Files.isRegularFile(file)) {
            send(exchange, 404,
                "{\"error\":\"File not found!\"}");
            return;
        }

        String contentType = "text/plain; charset=UTF-8";

        if (path.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (path.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (path.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        byte[] bytes = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType
        );

        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
