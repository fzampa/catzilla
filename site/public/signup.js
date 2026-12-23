// Sign-ups have no backend yet, so say that instead of pretending the address was saved.
// Replace this file when the sign-up endpoint exists (docs/landing-page.md, step 3).
for (const form of document.querySelectorAll('[data-signup]')) {
  form.addEventListener('submit', (event) => {
    event.preventDefault();
    form.querySelector('[role="status"]').textContent =
      "Sign-ups aren't open yet, so your address wasn't saved. Please come back soon.";
  });
}
