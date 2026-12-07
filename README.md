# Hearthstay Hotel Management System — Software Testing Project

**Target Application:** [Hearthstay Hotel Management System Demo](https://www.altapplabs.com/demos/hotel-management-system)  
**Focus Areas:** Room Records, Create / Read / Update / Delete (Reset), Form Validation, RBAC, Performance, & CI/CD

---

## Deliverables Checklist

| # | Deliverable | Location | Status |
|---|---|---|---|
| 1 | **Selenium POM Framework (6 Critical Scenarios)** | `selenium-framework/` | Done (6/6 Passing) |
| 2 | **Cypress E2E Automation (1 Scenario)** | `cypress-tests/` | Done (1/1 Passing) |
| 3 | **JMeter Load Test Scenarios (3 Scenarios)** | `jmeter-tests/` | Done (3 Plans + HTML Dashboards) |
| 4 | **Extent Reports** | `selenium-framework/reports/ExtentReport.html` | Done |
| 5 | **Screenshots & Logging** | `selenium-framework/reports/screenshots/` & `selenium-framework/logs/test-execution.log` | Done |
| 6 | **Defect Report** | `docs/Defect_Report.md` & `docs/Defect_Report.csv` | Done (12 Defects Logged) |
| 7 | **Traceability Matrix (RTM)** | `docs/Traceability_Matrix.md` & `docs/Traceability_Matrix.csv` | Done (10/10 Requirements Mapped) |
| 8 | **Jenkins Pipeline** | `Jenkinsfile` | Done |

---

## Quick Run Commands

```bash
# 1. Selenium POM + Extent Report + Screenshots + Logs
cd selenium-framework && mvn test -Dheadless=true

# 2. Cypress E2E Test
cd ../cypress-tests && npm run cy:run

# 3. JMeter Load Tests (3 Scenarios + HTML Dashboards)
cd ../jmeter-tests && ./run-all.sh
```
