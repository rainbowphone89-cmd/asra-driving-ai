# ASRA COST LEDGER

Updated: 2026-09-19
Phase: 0 documentation only

## Recorded usage

No ASRA production/model/map/navigation API calls, cloud builds, deployments or paid account changes were initiated in this task.
No measured ASRA API/runtime charges recorded.
Work research/tool usage is not metered by an ASRA runtime ledger here; do not report its total cost as measured zero.
Existing AWS/account subscriptions were not inspected.

## Verified public price references

See PHASE_0_FEASIBILITY_REPORT.md section9 for Kakao quota/tiers, OpenAI model/voice/search rates, Apple/Codemagic and AWS references.
All rates are 2026-09-19 observations, not a vendor invoice or contractual entitlement.
USD/KRW, VAT, Fast/long-context/cache writes, quota allocation and promotional changes must be separate.
SDK 1원/request must NOT be converted to 1원/drive. Billable SDK request semantics pending G0.
Unverified costs remain UNKNOWN.

## Cost-engine contract (design only)

Immutable per-attempt event with idempotent ingestion:
provider/request/event IDs, driver pseudonym, session, platform, UTC and Asia/Seoul day, model/snapshot/service tier, text/cache/audio units, search/API/mode counts, retry lineage, success/latency, price version/currency, estimated and reconciled cost.

Rollups: request → navigation session → active driver/day → driver/month.
A cross-midnight session is split by event day for daily rollups.
App-level free quota is not granted independently to each driver.
Distinguish gross list cost, quota allocation, expected payable and invoice-confirmed actual.
Protect concurrent budget limits with reservation + settlement; reject new nonessential AI when exhausted, do not stop active safe navigation.
Never substitute missing usage with zero, double-count reasoning tokens, or assume cancellation refunds generated audio.

Proposed retention:30-day operational usage events,13-month non-content monthly aggregates, subject to legal/purpose review.
No speech/location payload in the cost ledger.

## Arithmetic check — NOT a forecast

1000 uncached input +100 output text tokens:
Luna $0.00032; Terra $0.0032; Sol $0.006; Astra $0.015.
Hypothetical daily20 Luna+5 Terra+2 Sol+0 Astra = $0.0344 text only,30 days = $1.032.
Voice, search, map/navigation, infrastructure, retries, taxes and currency conversion are EXCLUDED.
No all-in driver cost or profitability claim until real metering and invoice reconciliation.

NEXT EXACT TASK: obtain written Kakao Mobility G0 billing/terms confirmation as specified in CURRENT_HANDOFF.
