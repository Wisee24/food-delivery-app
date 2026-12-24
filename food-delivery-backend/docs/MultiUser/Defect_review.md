# Defect review · 23 December 2026

The Lab 4 logs retain the original findings. Retested means the named checks passed. Only DEF-01 has a recorded closure. Report references use Bao_cao_Nhom08_kem_demo.pdf.

| ID | Original finding | Current evidence | Resolution or remaining check |
|---|---|---|---|
| DEF-01 | Removal restored extra stock | Closed | UT-30 and TC-37 passed. A repeated removal left stock unchanged. |
| DEF-02 | HTTP error handling | Retested | Page 225 lists the 400, 401, 404 and 409 responses checked. Other exceptions still need review. |
| DEF-03 | Duplicate user query | Retested | Both service paths use one locked lookup. The test checks calls, not SQL latency (page 223). |
| DEF-04 | Fixed CORS origin | Review | Verify permitted origins for each deployment. The same-origin classroom gateway covers one setup. |
| DEF-05 | Account state flags | Review | Agree on lockout and expiry rules before defining acceptance tests. |
| DEF-06 | JWT configuration | Review | Check key management and token lifetime for each profile before release. |
| DEF-07 | Repeated dish entries | Design review | UT-39 and UI-11 cover two servings. Decide separately whether the model needs explicit order lines. |
| DEF-08 | Role permissions | Retested | TC-48/49 and MU-11 check denial for customers and privileged operations. Review new routes separately. |
| DEF-09 | Authentication failures | Retested | Missing credentials and unknown logins returned 401. Invalid login supplied no token (page 225). |
| DEF-10 | Input validation | Retested | Blank names, invalid email, invalid prices and malformed stock returned 400. Zero stock remained valid. |
| DEF-11 | Entity relationships | Review | Exercise entity equality, hashing and string conversion on cyclic relationships before closure. |
| DEF-12 | Helper parameters | Review | Review token expiry parameters and remaining code findings. Passing functional tests cannot settle these. |
| DEF-13 | Duplicate pending orders | Retested | Four first reads shared a pending order. See page 223, MU-08 and the OrderApiTest regression. |
| DEF-14 | Role unreadable on restart | Fresh DB pass | Role and order status now use VARCHAR. MU-09 passed on a new database. Migration remains untested. |
| DEF-15 | Recent writes lost on stop | Fresh DB pass | WRITE_DELAY=0 enabled. MU-09 restored login, one serving and stock of seven after restart. |
