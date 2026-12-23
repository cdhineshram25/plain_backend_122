/* Sends the Consultation Inquiry form to the Java backend: POST /api/inquiries */
const API_URL = "/api/inquiries";   // same server, so no CORS setup is needed

const form = document.getElementById("inquiry-form");
const statusEl = document.getElementById("form-status");
const submitBtn = document.getElementById("submit-btn");

function clearErrors() {
  form.querySelectorAll("[data-error-for]").forEach(el => { el.textContent = ""; });
  form.querySelectorAll("[aria-invalid]").forEach(el => el.removeAttribute("aria-invalid"));
  statusEl.textContent = "";
  statusEl.className = "status";
}

function showStatus(message, ok) {
  statusEl.textContent = message;
  statusEl.className = "status " + (ok ? "ok" : "bad");
}

function showFieldErrors(errors) {
  let firstInvalid = null;
  Object.entries(errors || {}).forEach(([field, message]) => {
    const slot = form.querySelector('[data-error-for="' + field + '"]');
    const input = form.elements[field];
    if (slot) slot.textContent = message;               // textContent = safe against HTML injection
    if (input) {
      input.setAttribute("aria-invalid", "true");
      if (!firstInvalid) firstInvalid = input;
    }
  });
  if (firstInvalid) firstInvalid.focus();
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearErrors();
  submitBtn.disabled = true;

  const payload = {
    fullName: form.elements.fullName.value,
    organization: form.elements.organization.value,
    workEmail: form.elements.workEmail.value,
    phone: form.elements.phone.value,
    serviceInterest: form.elements.serviceInterest.value,
    details: form.elements.details.value,
    consent: form.elements.consent.checked,
    website: form.elements.website.value        // honeypot, must stay empty
  };

  try {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await response.json().catch(() => ({}));

    if (response.status === 201) {
      form.reset();
      showStatus("Thank you. Your request was received. Reference number: " + data.referenceNumber, true);
    } else if (response.status === 400) {
      showFieldErrors(data.errors);
      showStatus(data.message || "Please correct the highlighted fields.", false);
    } else if (response.status === 429) {
      showStatus(data.message || "Too many submissions. Please try again later.", false);
    } else {
      showStatus("Something went wrong. Please call or email us directly.", false);
    }
  } catch (err) {
    showStatus("Network error. Please check your connection or contact us directly.", false);
  } finally {
    submitBtn.disabled = false;
  }
});
