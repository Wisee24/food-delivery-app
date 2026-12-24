# Backend documents

> **24 December 2026 • [SRS V3.0](SRS.md)** — See [pages 58–61](SRS_Food_Delivery_App.pdf#page=58) for the updated traceability tables. The earlier dated test results use their original inputs. A fresh non-test database now has four accounts. Development H2 resets on restart, while the shared profile uses a file.

> **23 December 2026.** The [isolated rerun](MultiUser/Run_2026-12-23/Verification.txt) passed 121 backend, 5 live HTTP and 13 frontend tests. See [12 shared-session scenarios](MultiUser/Run_2026-12-23/results.json) and the [defect review](MultiUser/Defect_review.md). Earlier counts and issue states below describe the dated baseline.

> **19 December 2026 update.** Earlier failure labels and method names below describe the baseline. Consult [retest outcomes](./Retest_2026-12-19.md) and the [case-to-method review](./G8-27_Ra_soat_AI.csv) for the current build.


## Read or print

| Document | Word | PDF |
|---|---|---|
| Software Requirements Specification | [Edit](./SRS_Food_Delivery_App.docx) | [Read / print](./SRS_Food_Delivery_App.pdf) |
| Combined testing documents | [Edit](./TestDocuments_Combined.docx) | [Read / print](./TestDocuments_Combined.pdf) |
| Lab 3 — Automation Testing | [Edit](./Lab3_AutomationTesting.docx) | [Read / print](./Lab3_AutomationTesting.pdf) |

The combined volume contains Test Plan, Test Specification, Black-Box Test Cases, Unit Test Case Designs, Test Report and Defect List, in that order. It preserves the reviewed source content and case IDs, with the wide case tables presented as individual entries. The SRS keeps the backend baseline separate from its frontend appendix.

## Lab workbooks

- [Lab 1 — Black-Box Test Cases](./Lab1_BlackBoxTestCases.xlsx): 50 backend designs, 12 UI designs, setup notes and a traceability matrix.
- [Lab 2 — Unit Test Case Designs](./Lab2_UnitTestCases.xlsx): 56 cases grouped by 28 functions, with a calculated test report.

- [Lab 3 — Execution inventory](./Lab3_Execution.xlsx) lists the backend and web methods.
- [Lab 4 — Unit log](./Lab4_Unit_Test_Defect_Log.xlsx) and [system log](./Lab4_System_Test_Defect_Log.xlsx) partition the 13 finding IDs.
- [Lab 4 — Browser evidence](./Lab4_Browser_Evidence.pdf) records the separate follow-up on Edge, with screenshots. DEF-13 adds an open High finding to the 12-item baseline.

The Lab 3 document explains the 56 automated unit tests and 55 automated API integration tests, their implementation, run commands and recorded evidence. Its execution baseline is December 18, 2026.

## Markdown sources

- [SRS](./SRS.md)
- [Test Plan](./TestPlan.md)
- [Test Specification](./TestSpecification.md)
- [Black-Box Test Cases](./TestCases.md)
- [Unit Test Case Designs](./UnitTestCases.md)
- [Lab 3 — Automation Testing](./AutomationTesting.md)
- [Test Report](./TestReport.md)
- [Defect List](./DefectList.md)
- [Mid-Term Progress Report](./MidTermReport.md)

Execution results and verification limits are maintained in TestReport.md. A passing characterization test does not establish that the intended requirement is satisfied.
