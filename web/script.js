
// Change between website sections
function showSection(sectionId) {
    document.querySelectorAll(".section").forEach(section => {
        section.classList.remove("active");
    });

    document.getElementById(sectionId).classList.add("active");
}

// Send data to Java backend
async function sendData(url, data) {
    const response = await fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: new URLSearchParams(data)
    });

    const result = await response.json();

    if (!response.ok) {
        throw new Error(result.error || "Something went wrong");
    }

    return result;
}

// Load all information from Java
async function loadData() {
    try {
        const [books, members, issues] = await Promise.all([
            fetch("/api/books").then(r => r.json()),
            fetch("/api/members").then(r => r.json()),
            fetch("/api/issues").then(r => r.json())
        ]);

        // Dashboard
        document.getElementById("totalBooks").textContent = books.length;
        document.getElementById("totalMembers").textContent = members.length;

        document.getElementById("issuedBooks").textContent =
            books.filter(book => !book.available).length;

        // Book table
        document.getElementById("bookTable").innerHTML =
            books.map(book => `
                <tr>
                    <td>${book.id}</td>
                    <td>${escapeHTML(book.title)}</td>
                    <td>${escapeHTML(book.author)}</td>
                    <td>${book.available ? "Available" : "Issued"}</td>
                </tr>
            `).join("");

        // Member table
        document.getElementById("memberTable").innerHTML =
            members.map(member => `
                <tr>
                    <td>${member.id}</td>
                    <td>${escapeHTML(member.name)}</td>
                    <td>${escapeHTML(member.phone)}</td>
                </tr>
            `).join("");

        // Issue table
        document.getElementById("issueTable").innerHTML =
            issues.map(record => `
                <tr>
                    <td>${record.bookId}</td>
                    <td>${escapeHTML(record.bookTitle)}</td>
                    <td>${escapeHTML(record.memberName)}</td>
                    <td>${record.issueDate}</td>
                    <td>${record.dueDate}</td>
                    <td>${record.returned ? "Returned" : "Issued"}</td>
                </tr>
            `).join("");

    } catch (error) {
        alert("Could not load library information: " + error.message);
    }
}

// Add book
document.getElementById("bookForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    try {
        await sendData("/api/books", {
            id: document.getElementById("bookId").value,
            title: document.getElementById("bookTitle").value,
            author: document.getElementById("bookAuthor").value
        });

        alert("Book added successfully!");
        this.reset();
        await loadData();

    } catch (error) {
        alert(error.message);
    }
});

// Register member
document.getElementById("memberForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    try {
        await sendData("/api/members", {
            id: document.getElementById("memberId").value,
            name: document.getElementById("memberName").value,
            phone: document.getElementById("memberPhone").value
        });

        alert("Member registered successfully!");
        this.reset();
        await loadData();

    } catch (error) {
        alert(error.message);
    }
});

// Search book
async function searchBook() {
    const id = document.getElementById("searchBookId").value;

    if (!id) {
        alert("Please enter a Book ID");
        return;
    }

    try {
        const response = await fetch("/api/books/" + encodeURIComponent(id));
        const book = await response.json();

        if (!response.ok) {
            throw new Error(book.error || "Book not found");
        }

        document.getElementById("searchResult").textContent =
            "Title: " + book.title +
            " | Author: " + book.author +
            " | Status: " + (book.available ? "Available" : "Issued");

    } catch (error) {
        document.getElementById("searchResult").textContent = error.message;
    }
}

// Issue book
document.getElementById("issueForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    try {
        await sendData("/api/issue", {
            bookId: document.getElementById("issueBookId").value,
            memberId: document.getElementById("issueMemberId").value
        });

        alert("Book issued successfully!");
        this.reset();
        await loadData();

    } catch (error) {
        alert(error.message);
    }
});

// Return book
document.getElementById("returnForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    try {
        const result = await sendData("/api/return", {
            bookId: document.getElementById("returnBookId").value
        });

        alert("Book returned successfully!\nFine: Rs. " + result.fine);
        this.reset();
        await loadData();

    } catch (error) {
        alert(error.message);
    }
});

// Prevent HTML entered by users from being interpreted as markup
function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// Load information when website opens
loadData();
