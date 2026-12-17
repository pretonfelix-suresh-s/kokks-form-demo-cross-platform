# Kokk's Form Demo — Cross-Platform Dynamic Schema Form Builder (Web + Native Android)

**Platforms:** Responsive HTML/JS Web App (`/web`) & Native Kotlin / Jetpack Compose Android App (`/android`)

---

## Product Overview

**Kokk's Form Demo** is a cross-platform dynamic workflow form prototype designed to validate **conditional field rendering and dependent business rules** across both Web and Native Android without relying on an embedded WebView.

---

## Shared Functional Specification

1. **Common Customer Intake Fields:** Customer name (required), location (required), email, and phone.
2. **Dependent Workflow Type Selector:** Supports four operational categories:
   - `Business Development`
   - `Renewal`
   - `Maintenance`
   - `Customer Support`
3. **Cascading Conditional Fields:** Selecting a Form Type updates the secondary dependent dropdown and renders field-specific text, number, date, time, dropdown, radio, and checkbox controls with required-field validation.

---

## Repository Structure

- [`web/index.html`](web/index.html) — Interactive Web prototype (`Customer Form Creator`).
- [`android/`](android/README.md) — Native Android (Kotlin + Jetpack Compose / Material 3, Android 6.0+ API 23) implementation mirroring the exact form schema and behavior.
