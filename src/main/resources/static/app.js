const participantsEl = document.getElementById("participants");
const template = document.getElementById("participant-template");
const form = document.getElementById("draw-form");
const statusEl = document.getElementById("status");
const drawButton = document.getElementById("draw-button");

function addParticipant() {
    const node = template.content.cloneNode(true);
    node.querySelector(".remove").addEventListener("click", (event) => {
        if (participantsEl.children.length <= 3) {
            showStatus("São necessários pelo menos 3 participantes.", "error");
            return;
        }
        event.target.closest(".participant").remove();
    });
    participantsEl.appendChild(node);
}

function showStatus(message, type) {
    statusEl.textContent = message;
    statusEl.className = type || "";
}

document.getElementById("add-participant").addEventListener("click", addParticipant);

for (let i = 0; i < 3; i++) {
    addParticipant();
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const participants = [...participantsEl.querySelectorAll(".participant")].map((row) => ({
        name: row.querySelector(".name").value.trim(),
        email: row.querySelector(".email").value.trim()
    }));

    const emails = participants.map((p) => p.email.toLowerCase());
    if (new Set(emails).size !== emails.length) {
        showStatus("Há e-mails duplicados na lista.", "error");
        return;
    }

    drawButton.disabled = true;
    drawButton.textContent = "Sorteando e enviando e-mails...";
    showStatus("", "");

    try {
        const response = await fetch("/api/draw", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ participants })
        });
        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(data.error || "Não foi possível realizar o sorteio.");
        }

        showStatus("🎉 " + data.message, "success");
    } catch (error) {
        showStatus(error.message, "error");
    } finally {
        drawButton.disabled = false;
        drawButton.textContent = "🎲 Sortear e enviar e-mails";
    }
});
