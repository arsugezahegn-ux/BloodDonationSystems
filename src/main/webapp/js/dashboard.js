const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

const staffName = document.getElementById("staffName");
const requestsList = document.getElementById("requestsList");

staffName.textContent = localStorage.getItem("staffName") || "Hospital Staff";

async function loadRequests() {
    requestsList.textContent = "Loading requests...";

    try {
        const response = await fetch(API + "/hospital-requests", {
            method: "GET",
            credentials: "include"
        });

        const data = await response.json();

        if (response.status === 401 || response.status === 403) {
            alert("Please log in with an authorized hospital account.");
            window.location.href = "login.html";
            return;
        }

        if (!response.ok || !data.success) {
            requestsList.textContent = data.message || "Unable to load requests.";
            return;
        }

        const requests = data.requests || [];

        document.getElementById("pendingRequests").textContent =
            requests.filter(r => r.status === "Pending").length;

        document.getElementById("emergencyRequests").textContent =
            requests.filter(r => r.urgency === "Emergency").length;

        document.getElementById("completedDonations").textContent =
            requests.filter(r => r.status === "Completed").length;

        requestsList.innerHTML = "";

        if (requests.length === 0) {
            requestsList.textContent = "No blood requests found.";
            return;
        }

        requests.forEach(request => {
            const card = document.createElement("div");
            card.className = "request-card";

            const title = document.createElement("h3");
            title.textContent = "Request #" + request.requestId;

            const details = [
                "Recipient: " + request.fullName,
                "Phone: " + request.phone,
                "Blood group: " + request.bloodGroup,
                "Units needed: " + request.unitsNeeded,
                "Urgency: " + request.urgency,
                "Status: " + request.status
            ];

            card.appendChild(title);

            details.forEach(detail => {
                const paragraph = document.createElement("p");
                paragraph.textContent = detail;
                card.appendChild(paragraph);
            });

            requestsList.appendChild(card);
        });

    } catch (error) {
        requestsList.textContent = "Could not connect to the backend server.";
    }
}

document.getElementById("logoutBtn").addEventListener("click", async () => {
    try {
        await fetch(API + "/logout", {
            method: "POST",
            credentials: "include"
        });
    } finally {
        localStorage.removeItem("staffName");
        localStorage.removeItem("role");
        window.location.href = "login.html";
    }
});

loadRequests();