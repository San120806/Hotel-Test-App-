# Requirement Traceability Matrix (RTM) — Hearthstay Hotel Management System

**Project:** Hearthstay Hotel Management System (`https://www.altapplabs.com/demos/hotel-management-system`)  
**Scope:** Functional Automation (Selenium POM & Cypress), Performance Testing (JMeter), and Exploratory QA  

---

## Traceability Matrix

| Req ID | Requirement Description | Module / Feature | Test Case ID | Automation Tool / Artifact | Execution Result | Linked Defect IDs |
|---|---|---|---|---|---|---|
| **REQ-01** | System shall display room overview cards and allow inspecting complete room booking details & tabs | Overview & Details Modal | `TC_SEL_01` | Selenium (`HotelManagementTest.tc01_verifyOverviewRoomCardsAndInspectRecord`) | **PASS** | `DEF-01` |
| **REQ-02** | Users shall be able to create new room booking records and see updated KPI totals & Reports rows | Availability / Create Form | `TC_SEL_02`, `TC_CYP_01` | Selenium (`tc02_createNewRoomBookingRecord`), Cypress (`hotel-room-lifecycle.cy.js`) | **PASS** | `DEF-01`, `DEF-03`, `DEF-10` |
| **REQ-03** | Users shall be able to update existing room booking details, rates, and advance workflow stages | Booking Details & Edit Modal | `TC_SEL_03`, `TC_CYP_01` | Selenium (`tc03_updateRoomRecordAndAdvanceStage`), Cypress (`hotel-room-lifecycle.cy.js`) | **PASS** | `DEF-08`, `DEF-10` |
| **REQ-04** | Users shall be able to filter/search records and delete or restore sample room records cleanly | Workspace Search / Reset | `TC_SEL_04`, `TC_CYP_01` | Selenium (`tc04_searchFilterAndResetSampleRecords`), Cypress (`hotel-room-lifecycle.cy.js`) | **PASS** *(Delete absent; Reset verified)* | `DEF-05`, `DEF-06`, `DEF-07` |
| **REQ-05** | Form validation shall prevent submission of empty required fields and invalid (`<= 0`) room rates | Create/Edit Form Validation | `TC_SEL_05` | Selenium (`tc05_verifyFormValidationEmptyAndInvalidValue`) | **PASS** *(Native HTML5 checks pass; whitespace bypass logged)* | `DEF-02`, `DEF-03` |
| **REQ-06** | Role perspectives (`Manager` vs `Reviewer`) shall enforce module visibility and action permissions; Managers can add notes | RBAC & Notes & Files | `TC_SEL_06` | Selenium (`tc06_verifyRolePerspectiveAndAddInternalNote`) | **PASS** *(Modal actions disabled; New booking gap logged)* | `DEF-04`, `DEF-09` |
| **REQ-07** | Application shall handle baseline normal load (10 concurrent users) with HTTP 200 and `< 5000 ms` latency | Web Delivery / Performance | `JM_01` | JMeter (`scenario1_baseline_load.jmx`) | **PASS** (`Avg 136ms`, `0.00%` err) | `DEF-11` |
| **REQ-08** | Application shall serve demo page, solution page, and room media assets reliably under 20 concurrent users | Multi-Route & Assets | `JM_02` | JMeter (`scenario2_multi_route_assets.jmx`) | **FAIL (1.25% err)** (`2/160` socket timeouts) | `DEF-12` |
| **REQ-09** | Application shall sustain a 40-user spike burst within 4s without HTTP errors or SLA breach | Spike Traffic / CDN | `JM_03` | JMeter (`scenario3_spike_traffic.jmx`) | **PASS** (`Avg 52ms`, `0.00%` err) | — |
| **REQ-10** | Execution pipeline shall produce HTML reports, failure/step screenshots, and execution logs | Reporting & Observability | Suite Listeners | ExtentReports (`ExtentReport.html`), Logback (`test-execution.log`), Cypress Video, JMeter Dashboards | **PASS** | — |

---

## Coverage Summary
- **Total Requirements Covered:** 10 / 10 (**100%**)
- **Selenium POM Scenarios Executed:** 6 / 6 Passed
- **Cypress E2E Scenarios Executed:** 1 / 1 Passed
- **JMeter Load Scenarios Executed:** 3 executed (`JM_01` Passed, `JM_02` 2/160 socket timeouts logged as `DEF-12`, `JM_03` Passed)
- **Defects Identified & Linked:** 12 (`DEF-01` through `DEF-12`)
