const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

const userName = localStorage.getItem("fullName");
const role = localStorage.getItem("role");

if (!userName || role !== "HOSPITAL") {
    window.location.href = "login.html";
}

document.getElementById("hospitalName").textContent = userName;

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

async function loadHospitalRequests() {
    const requestsList = document.getElementById("requestsList");

    try {
        const response = await fetch(API + "/hospital-requests", {
            method: "GET",
            credentials: "include"
        });

        const result = await response.json();

        if (!result.success) {
            requestsList.textContent = result.message;
            return;
        }

        const requests = result.requests;

        document.getElementById("totalRequests").textContent = requests.length;

        document.getElementById("emergencyRequests").textContent =
            requests.filter(r => r.urgency === "Emergency" &&
                r.status === "Pending").length;

        document.getElementById("completedDonations").textContent =
            requests.filter(r => r.status === "Completed").length;

        if (requests.length === 0) {
            requestsList.textContent = "There are no blood requests yet.";
            return;
        }

        requestsList.innerHTML = requests.map(request => `
            <div class="request-card">
                <h3>Request #${request.requestId}</h3>
                <p>Recipient: ${escapeHTML(request.recipientName)}</p>
                <p>Blood Group: ${escapeHTML(request.bloodGroup)}</p>
                <p>Units Needed: ${request.unitsNeeded}</p>
                <p>Urgency: ${escapeHTML(request.urgency)}</p>
                <p>Recipient Phone: ${escapeHTML(request.phone)}</p>
                <p>Status: <span class="request-status">
                    ${escapeHTML(request.status)}
                </span></p>
                <p>Request Date: ${escapeHTML(request.requestDate)}</p>
            </div>
        `).join("");

    } catch (error) {
        requestsList.textContent = "Unable to load blood requests.";
        console.error(error);
    }
}

loadHospitalRequests();

document.getElementById("logoutBtn").addEventListener("click", async function (e) {
    e.preventDefault();

    try {
        await fetch(API + "/logout", {
            method: "POST",
            credentials: "include"
        });
    } catch (error) {
        console.error(error);
    }

    localStorage.clear();
    window.location.href = "login.html";
});