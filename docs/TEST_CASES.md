# Test cases

## Tariff

Up to 2 hours ₹100, then ₹40 for each started hour, at most ₹500 per 24 hours. Premium zone x1.5.
10% off when booked 14 or more days ahead. Each zone has 2 spaces.

## Automated

| ID | Case | Expected |
|---|---|---|
| TC-U-01 | 15 durations, zones and lead times | Price from the table |
| TC-U-02 | Zero-length stay; entry in the past | Rejected |
| TC-UI-01 | Get a price | Correct price, no booking made |
| TC-UI-02 | Book with plate `mh 12-ab 1234` | Row shows MH12AB1234, zone and price |
| TC-UI-03 | Empty, short, long and HTML plates | Error shown, no booking |
| TC-UI-04 | Exit before entry; entry in the past | Matching error |
| TC-UI-05 | Empty form | "Please fill in every field correctly" |
| TC-UI-06 | Third car in a full zone | Refused; other zone accepts it |
| TC-UI-07 | Cancel a booking | Row removed, space free again |
| TC-UI-08 | Success after an error | Old error disappears |
| TC-UI-09 | Labels | Every field has one |

## Manual checklist (not automated; run before a release)

| ID | Steps | Expected |
|---|---|---|
| TC-M-01 | Use only Tab, arrows and Enter to book | Possible, and focus is always visible |
| TC-M-02 | Open at 360 px width | No sideways scrolling, buttons reachable |
| TC-M-03 | Stop the server, press "Get price" | "Something went wrong, please try again" |
| TC-M-04 | Zoom to 200% | All text readable, nothing overlaps |
