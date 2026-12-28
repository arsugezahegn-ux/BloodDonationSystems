const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

document.getElementById("loginForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const message = document.getElementById("message");

    try {
        const response = await fetch(API + "/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            credentials: "include",
            body: new URLSearchParams({ email, password })
        });

        const data = await response.json();

        if (response.ok && data.success && data.role === "HOSPITAL") {
            localStorage.setItem("staffName", data.fullName);
            window.location.href = "dashboard.html";
        } else {
            message.textContent = "Access denied. Hospital staff only.";
        }
    } catch (error) {
        message.textContent = "Unable to connect to the server.";
    }
});