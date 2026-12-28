const API = "http://localhost:8080/blood-donation-system-1.0-SNAPSHOT";

document.getElementById("searchForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const bloodGroup = document.getElementById("bloodGroup").value;
    const results = document.getElementById("results");

    results.innerHTML = "Searching...";

    try {
        const response = await fetch(
            API + "/find-donors?bloodGroup=" + encodeURIComponent(bloodGroup),
            {
                method: "GET",
                credentials: "include"
            }
        );

        const data = await response.json();

        if (data.success && data.donors.length > 0) {
            results.innerHTML = "<h3>Available Donors</h3>";

            data.donors.forEach(donor => {
                results.innerHTML += `
                    <div class="about">
                        <h3>${donor.fullName}</h3>
                        <p>Blood Group: ${donor.bloodGroup}</p>
                        <p>Phone: ${donor.phone}</p>
                        <p>Address: ${donor.address}</p>
                    </div>
                `;
            });

        } else {
            results.innerHTML = "<p>No available donors found for this blood group.</p>";
        }

    } catch (error) {
        results.innerHTML = "<p>Unable to connect to the server.</p>";
        console.error(error);
    }
});