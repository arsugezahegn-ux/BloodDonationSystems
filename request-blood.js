const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

document.getElementById("requestForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const data = {
        bloodGroup: document.getElementById("bloodGroup").value,
        unitsNeeded: Number(document.getElementById("unitsNeeded").value),
        urgency: document.getElementById("urgency").value
    };

    const message = document.getElementById("message");

    try {
        const response = await fetch(API + "/blood-request", {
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
            document.getElementById("requestForm").reset();
        }

    } catch (error) {
        message.textContent = "Cannot connect to the server.";
        message.style.color = "red";
        console.error(error);
    }
});