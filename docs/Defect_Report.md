# Defect Report — Hearthstay Hotel Management System

**Application Under Test (AUT):** Hearthstay Hotel Management System (`https://www.altapplabs.com/demos/hotel-management-system`)  
**Environment:** Chrome 158 (macOS 15.7.7 arm64), Electron 118 (Cypress 13.17.0), Apache JMeter 5.6.3  
**Testing Scope:** Room Records, Create / Read / Update / Delete, Form Validation, RBAC, UI/Accessibility, and Load/Performance  

---

## Summary by Severity

| Severity | Count | Defect IDs |
|---|---:|---|
| **High** | 4 | `DEF-01`, `DEF-02`, `DEF-03`, `DEF-04` |
| **Medium** | 5 | `DEF-05`, `DEF-06`, `DEF-07`, `DEF-08`, `DEF-12` |
| **Low** | 3 | `DEF-09`, `DEF-10`, `DEF-11` |
| **Total** | **12** | |

---

## Detailed Defect Log

### DEF-01: Newly Created Room Record Fields Mapped to Wrong Labels in `Record information`
- **Severity:** High | **Priority:** High | **Status:** Open | **Module:** Availability / Booking Details Modal
- **Steps to Reproduce:**
  1. Open `Workspace` tab and click **`New booking`**.
  2. Fill `Booking name` = `"Classic King · Room 205"`, `Resource / customer alias` = `"King bed · City view"`, `Value (₦)` = `"120000"`, `Owner` = `"Demo team"`, `Stage` = `"Requested"`, `Date` = `"2026-11-16"`.
  3. Click **`Save sample record`**, then open the newly created `NEW-XXXXXX` record in `Booking details` → `Details` → `Record information`.
- **Expected Result:** `Room reference`, `Room type`, `Rate plan`, `Guest reference`, and `Booking reference` show accurate room/booking metadata matching seed records (`HOS-100`).
- **Actual Result:** Fields are shifted/mis-mapped: `Room reference` displays alias (`"King bed · City view"`), `Room type` displays owner (`"Demo team"`), `Rate plan` displays generated ID (`"NEW-213071"`), `Guest reference` displays stage (`"Requested"`), and `Booking reference` displays date (`"2026-11-16"`).

### DEF-02: Whitespace-Only Input Bypasses Required Validation on `Booking name`
- **Severity:** High | **Priority:** High | **Status:** Open | **Module:** Create / Edit Sample Record Form
- **Steps to Reproduce:**
  1. Click **`New booking`** in `Workspace`.
  2. Enter `"   "` (spaces only) in `Booking name`, fill valid `Resource / customer alias`, `Value (₦)` = `"100000"`, `Owner` = `"Demo team"`.
  3. Click **`Save sample record`**.
- **Expected Result:** Leading/trailing whitespace is trimmed and empty/whitespace-only `Booking name` is rejected with a validation message.
- **Actual Result:** Submission succeeds (`NEW-XXXXXX created in Availability.`), and the record card renders an empty/blank `<h3>` heading. *(By contrast, `Add note` properly trims whitespace.)*

### DEF-03: Missing Duplicate Room / Double-Booking Conflict Validation
- **Severity:** High | **Priority:** Medium | **Status:** Open | **Module:** Room Availability & Scheduling
- **Steps to Reproduce:**
  1. Verify `"Classic King · Room 201"` already exists on `2026-11-16` (`9:00`, MON 16).
  2. Click **`New booking`**, enter `Booking name` = `"Classic King · Room 201"`, `Date` = `"2026-11-16"`, `Value (₦)` = `"120000"`, and save.
- **Expected Result:** System warns or blocks double-booking the exact same room on the same date/slot.
- **Actual Result:** Second booking saves without warning and displays two simultaneous bookings for Room 201 on MON 16 at `9:00`.

### DEF-04: `Reviewer` Role Can Still Create New Records (`New booking` Remains Enabled)
- **Severity:** High | **Priority:** High | **Status:** Open | **Module:** Role Perspective / RBAC
- **Steps to Reproduce:**
  1. Check `Roles and permissions` → `Reviewer` (Edit = unchecked, Approve = unchecked).
  2. Switch `View as` dropdown to **`Reviewer`**.
  3. Open `Workspace` tab and inspect **`New booking`** button.
- **Expected Result:** Consistent with read-only `Reviewer` permissions (where `Edit details` and `Move to Confirmed` are disabled), **`New booking`** should also be disabled or hidden.
- **Actual Result:** **`New booking`** stays enabled and allows a `Reviewer` user to create new records.

### DEF-05: Missing Per-Record Delete Functionality & Non-Functional Bulk Checkboxes
- **Severity:** Medium | **Priority:** High | **Status:** Open | **Module:** Availability / Reports / Tabular Modules
- **Steps to Reproduce:**
  1. Open any record in `Booking details` or `Edit sample record`.
  2. Switch to `Reports` tab and select one or more row checkboxes (or `Select all visible records`).
- **Expected Result:** Users can delete an individual room/booking record or perform bulk delete/actions on selected rows.
- **Actual Result:** No Delete option exists anywhere per record (only global **`Reset sample`** exists), and checking table rows triggers no bulk action bar.

### DEF-06: `Workspace` Calendar Hides Out-of-Week Records While Footer Claims All Records Shown
- **Severity:** Medium | **Priority:** Medium | **Status:** Open | **Module:** Workspace Calendar View
- **Steps to Reproduce:**
  1. Open `Availability` → `Workspace` tab (displays `16–22 November 2026`).
  2. Count visible cards in the 7-day calendar vs the footer text.
- **Expected Result:** Calendar displays all 9 records or footer accurately states how many are in the visible date window.
- **Actual Result:** Only 7 records (`Nov 16–22`) are rendered (`HOS-107` on Nov 23 and `HOS-108` on Nov 24 are hidden), yet the footer states `"Showing 9 of 9 sample records"`. Searching `"Suite"` similarly reports `"Showing 4 of 10 sample records"` while rendering 3 cards.

### DEF-07: `Inspect first record` Ignores Active Empty Search/Filter State
- **Severity:** Medium | **Priority:** Low | **Status:** Open | **Module:** Workspace Toolbar & Search
- **Steps to Reproduce:**
  1. In `Workspace`, type `"nonexistent-room"` in `"Search product records"` (`Showing 0 of 9 sample records`).
  2. Click **`Record details`** (`aria-label="Inspect first record"`).
- **Expected Result:** Button is disabled or shows a `"No matching records"` message; calendar shows an empty state.
- **Actual Result:** Calendar displays blank columns with no empty-state text, and clicking `Record details` still opens unfiltered `HOS-100`.

### DEF-08: Non-Hospitality Placeholder Data Leaked Across HMS Modules
- **Severity:** Medium | **Priority:** Medium | **Status:** Open | **Module:** Resources / Guest Records / Rate Plans / Requests
- **Steps to Reproduce:**
  1. Navigate through `Resources and availability`, `Guest or customer records`, `Rate plans`, and `Customer requests` in the left sidebar.
- **Expected Result:** All modules display hotel-domain data (rooms, suites, hotel guests, nightly rate plans, housekeeping/concierge requests).
- **Actual Result:** Generic IT/CRM/SaaS sample data appears: `Laptop · AST-001`, `Generator · AST-002`, `Vehicle · AST-003`, `Cedar Logistics` CRM opportunities (`New lead → Proposal → Won`), monthly invoices, and `"Order tracking question"`.

### DEF-09: Sidebar Active Highlight & Module Count Mismatch
- **Severity:** Low | **Priority:** Low | **Status:** Open | **Module:** Left Sidebar Navigation
- **Steps to Reproduce:**
  1. Load the page initially and observe `Dashboard` vs `Availability`.
  2. Switch `View as` to **`Reviewer`** (which hides `Roles and permissions`).
- **Expected Result:** Active module highlight matches `Availability`, and module count dynamically updates to `11 CONNECTED MODULES` when `Roles and permissions` is hidden.
- **Actual Result:** On initial load, `Dashboard` is highlighted blue while `Availability` has the orange dot (`Workspace / Availability`), and `Reviewer` mode still displays `"12 CONNECTED MODULES"`.

### DEF-10: Missing Form Field `id`/`name` Attributes & Concatenated Modal Heading in Accessibility Tree
- **Severity:** Low | **Priority:** Medium | **Status:** Open | **Module:** Accessibility / DOM
- **Steps to Reproduce:**
  1. Open Chrome DevTools Issues panel and Accessibility Tree while `Create sample record` / `Edit sample record` modal is open.
- **Expected Result:** Form inputs carry semantic `id`/`name` attributes, and modal `<h2>` exposes `"New booking"` / `"Edit booking"` with whitespace.
- **Actual Result:** DevTools reports 15 `A form field element should have an id or name attribute` issues, and `<span>New</span><span>booking</span>` without a space node exposes `"Newbooking"` / `"Editbooking"` to screen readers.

### DEF-11: Console Errors & Unused CSS Preload Warnings
- **Severity:** Low | **Priority:** Low | **Status:** Open | **Module:** Browser Console / Asset Preloading
- **Steps to Reproduce:**
  1. Open DevTools Console on `/demos/hotel-management-system` and interact with modals/forms.
- **Expected Result:** Clean console without policy errors or unused preload warnings.
- **Actual Result:** Console logs `[error] Permissions policy violation: unload is not allowed in this document.` (2x) and `[warn] ...1aqb15fl9what.css was preloaded using link preload but not used within a few seconds`.

### DEF-12: Transient Socket Timeouts Under Multi-Route Concurrent Asset Load (`JM_02`)
- **Severity:** Medium | **Priority:** Medium | **Status:** Open | **Module:** Performance / Asset Delivery
- **Steps to Reproduce:**
  1. Run JMeter `scenario2_multi_route_assets.jmx` (20 threads, 10s ramp-up, 2 loops = 160 HTTPS requests across demo route, solution route, and `.webp` media assets).
- **Expected Result:** 0.00% error rate with all responses under 5000 ms SLA.
- **Actual Result:** 2 of 160 samples (1.25% error rate) failed with `java.net.SocketException: Operation timed out` (`03 GET Front Desk Hero Image` at `45,236 ms` and `02 GET HMS Solution Page` at `47,642 ms`).
