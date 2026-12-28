const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

const userName = localStorage.getItem("fullName");
const role = localStorage.getItem("role");

if (!userName || role !== "DONOR") {
    window.location.href = "login.html";
}

document.getElementById("welcomeMessage").textContent =
    "Welcome, " + userName + "!";

async function loadDonorProfile() {
    try {
        const response = await fetch(API + "/donor-profile", {
            method: "GET",
            credentials: "include"
        });

        const result = await response.json();

        if (result.success && result.profileExists) {
            document.getElementById("bloodGroup").value = result.bloodGroup;
            document.getElementById("age").value = result.age;
            document.getElementById("gender").value = result.gender;
            document.getElementById("address").value = result.address;
            document.getElementById("available").checked = result.available;
        }

    } catch (error) {
        console.error("Unable to load donor profile:", error);
    }
}

loadDonorProfile();

document.getElementById("donorForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const data = {
        bloodGroup: document.getElementById("bloodGroup").value,
        age: document.getElementById("age").value,
        gender: document.getElementById("gender").value,
        address: document.getElementById("address").value,
        available: document.getElementById("available").checked
    };

    const message = document.getElementById("message");

    try {
        const response = await fetch(API + "/donor-profile", {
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

    } catch (error) {
        message.textContent = "Cannot connect to the server.";
        message.style.color = "red";
    }
});

document.getElementById("logoutBtn").addEventListener("click", async function (e) {
    e.preventDefault();

    await fetch(API + "/logout", {
        method: "POST",
        credentials: "include"
    });

    localStorage.clear();
    window.location.href = "login.html";
});