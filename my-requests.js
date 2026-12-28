const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

async function loadMyRequests() {
    const requestsList = document.getElementById("requestsList");

    try {
        const response = await fetch(API + "/my-requests", {
            method: "GET",
            credentials: "include"
        });

        const result = await response.json();

        if (!result.success) {
            requestsList.textContent = result.message;
            return;
        }

        if (result.requests.length === 0) {
            requestsList.textContent = "You have not submitted any requests yet.";
            return;
        }

        requestsList.innerHTML = "";

        result.requests.forEach(request => {
            requestsList.innerHTML += `
                <div class="request-card">
                    <h3>Request #${request.requestId}</h3>
                    <p>Blood Group: ${request.bloodGroup}</p>
                    <p>Units Needed: ${request.unitsNeeded}</p>
                    <p>Urgency: ${request.urgency}</p>
                    <p>Status: <span class="request-status">${request.status}</span></p>
                    <p>Request Date: ${request.requestDate}</p>

                    ${request.status === "Pending" ? `
                        <button onclick="cancelRequest(${request.requestId})">
                            Cancel Request
                        </button>
                    ` : ""}
                </div>
            `;
        });

    } catch (error) {
        requestsList.textContent = "Unable to load your requests.";
        console.error(error);
    }
}

async function cancelRequest(requestId) {
    if (!confirm("Are you sure you want to cancel this blood request?")) {
        return;
    }

    try {
        const response = await fetch(API + "/cancel-request", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            credentials: "include",
            body: JSON.stringify({ requestId: requestId })
        });

        const result = await response.json();

        alert(result.message);

        if (result.success) {
            loadMyRequests();
        }

    } catch (error) {
        alert("Unable to cancel your request.");
        console.error(error);
    }
}

loadMyRequests();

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