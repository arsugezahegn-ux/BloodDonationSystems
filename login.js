const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

document.getElementById("loginForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const data = {
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    };

    const message = document.getElementById("message");

    try {
        const response = await fetch(API + "/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            credentials: "include",
            body: JSON.stringify(data)
        });

        const result = await response.json();

        message.textContent = result.message;
        message.style.color = result.success ? "green" : "red";

        if (result.success) {
            localStorage.setItem("fullName", result.fullName);
            localStorage.setItem("role", result.role);
            if (result.role === "DONOR") {
                window.location.href = "donor-dashboard.html";
            } else if (result.role === "RECIPIENT") {
                window.location.href = "my-requests.html";
            } else if (result.role === "HOSPITAL") {
                window.location.href = "hospital-dashboard.html";
            } else if (result.role === "ADMIN") {
                window.location.href = "admin-dashboard.html";
            }
        }

    } catch (error) {
        message.textContent = "Cannot connect to the server.";
        message.style.color = "red";
    }
});