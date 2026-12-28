const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

document.getElementById("registerForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const data = {
        fullName: document.getElementById("fullName").value,
        email: document.getElementById("email").value,
        password: document.getElementById("password").value,
        phone: document.getElementById("phone").value,
        role: document.getElementById("role").value
    };

    const message = document.getElementById("message");

    try {
        const response = await fetch(API + "/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const result = await response.json();

        message.textContent = result.message;
        message.style.color = result.success ? "green" : "red";

        if (result.success) {
            document.getElementById("registerForm").reset();
        }

    } catch (error) {
        message.textContent = "Cannot connect to the server.";
        message.style.color = "red";
    }
});