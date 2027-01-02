# Assignment 11 — HTML5, CSS3, and Bootstrap 5

A responsive, accessible **CampusConnect Student Profile & Registration** webpage built as a standalone single-file project using semantic HTML5, custom CSS3, and Bootstrap 5.

---

## What We Have Done

1. **Semantic HTML5 Student Profile Page (`index.html`)**
    * Built with proper HTML5 landmarks: `<header>`, `<nav>`, `<main>`, `<section>`, `<article>`, and `<footer>`.
    * Includes a hero banner, student profile card (B.Tech — Information Technology, Bannari Amman Institute of Technology), technical skills badges, and career objective.
2. **Accessible Student Registration Form**
    * Created inside the `#register` section with explicit `<label for="...">` associations, a `<fieldset>` / `<legend>` radio group for gender, and suitable HTML5 input types (`text`, `email`, `tel` with 10-digit `pattern`, `date`, `select`, `radio`, `textarea`, `checkbox`).
3. **CSS3 Box Model & Responsive Styling**
    * Embedded custom CSS inside `<style>` with `* { box-sizing: border-box; }`, consistent `margin`, `padding`, `border`, and `border-radius` rules, and responsive `@media` queries for tablet (`max-width: 767.98px`) and mobile (`max-width: 420px`) viewports.
4. **Flexbox + Bootstrap 5 Grid Layout**
    * Used **Flexbox** for the navigation bar and skill tags, and **Bootstrap 5.3.3 grid** (`container`, `row`, `col-lg-4`, `col-lg-8`, `col-md-6`) for the main page layout and form columns.
5. **Accessibility & Viewport Verification**
    * Prepared an accessibility checklist (`ACCESSIBILITY-CHECKLIST.md`) and verified responsive behavior at both **mobile (`375 × 812`)** and **desktop (`1280 × 800`)** viewports.

---

## How We Have Done It

1. **Combined Single-File Structure:** Merged the semantic HTML5 markup and custom CSS3 stylesheet into a single `index.html` file with Bootstrap 5 loaded via CDN, fixing the universal box-sizing reset (`* { box-sizing: border-box; }`).
2. **Responsive Testing:** Opened `index.html` in the browser and used DevTools Device Toolbar (`F12` → `Ctrl + Shift + M`) to inspect spacing, button stacking, navigation collapse, and zero horizontal overflow at `375px` and `1280px`.
3. **Accessibility Review:** Verified logical heading order (`h1` → `h2` → `h3`), explicit form labels, `aria-label` / `aria-expanded` / `aria-controls` on the navbar, and clear keyboard focus states.
4. **Repository Hygiene:** Added `.gitignore` to exclude IntelliJ IDEA (`.idea/`, `*.iml`) and OS metadata files from version control.

---

## Where Everything Is Located

| File / Folder                    | Purpose                                                                                                   |
|:---------------------------------|:----------------------------------------------------------------------------------------------------------|
| **`index.html`**                 | Single-file application containing semantic HTML5 markup, embedded custom CSS3, and Bootstrap 5 CDN links |
| **`ACCESSIBILITY-CHECKLIST.md`** | Checklist verifying landmarks, headings, form labels, contrast, focus states, and responsive usability    |
| **`.gitignore`**                 | Excludes IntelliJ IDEA project files (`.idea/`, `*.iml`), `.vscode/`, and OS temp files                   |
| **`README.md`**                  | Project overview documenting what, how, and where everything was built                                    |
| **Viewport Screenshots**         | Mobile (`375 × 812`) and Desktop (`1280 × 800`) screenshots captured for submission                       |

---

## How to Run Locally

No build tools or server are required:

1. Double-click **`index.html`** (or open it in Chrome/Edge).
2. Press **`F12` → `Ctrl + Shift + M`** to toggle between mobile (`375px`) and desktop (`1280px`) views.

---