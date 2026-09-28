async function loadDashboard() {

    try {

        const response =
            await fetch("/api/reports/dashboard");

        const data =
            await response.json();

        document.getElementById("revenue").innerText =
            "₹" + data.totalRevenue;

        document.getElementById("expenses").innerText =
            "₹" + data.totalExpenses;

        document.getElementById("netResult").innerText =
            "₹" + data.netResult;

    } catch (error) {

        console.log(
            "Dashboard data could not be loaded."
        );
    }


    try {

        const siloResponse =
            await fetch("/api/silos/units");

        const silos =
            await siloResponse.json();

        document.getElementById("totalSilos").innerText =
            silos.length;

        const activeSilos =
            silos.filter(
                silo => silo.status === "ACTIVE"
            );

        document.getElementById("activeSilos").innerText =
            activeSilos.length;

    } catch (error) {

        console.log(
            "Silo data could not be loaded."
        );
    }


    try {

        const customerResponse =
            await fetch("/api/business/customers");

        const customers =
            await customerResponse.json();

        document.getElementById("totalCustomers").innerText =
            customers.length;

    } catch (error) {

        console.log(
            "Customer data could not be loaded."
        );
    }
}


async function loadTelemetry() {

    try {

        const siloResponse =
            await fetch("/api/silos/units");

        const silos =
            await siloResponse.json();

        const table =
            document.getElementById("telemetryTable");

        table.innerHTML = "";

        for (const silo of silos) {

            const telemetryResponse =
                await fetch(
                    `/api/silos/telemetry/${silo.id}`
                );

            const telemetry =
                await telemetryResponse.json();

            for (const record of telemetry.slice(0, 3)) {

                const row =
                    document.createElement("tr");

                row.innerHTML = `
                    <td>${record.siloId}</td>
                    <td>${record.temperature ?? "-"}°C</td>
                    <td>${record.humidity ?? "-"}%</td>
                    <td>${record.status ?? "-"}</td>
                    <td>${record.timestamp ?? "-"}</td>
                `;

                table.appendChild(row);
            }
        }

    } catch (error) {

        console.log(
            "Telemetry could not be loaded."
        );
    }
}


window.onload = function () {

    loadDashboard();
    loadTelemetry();

};