# Drive relevance and immediate handoff verification

Product Android source is frozen at 5939d2d59d06c02d21aef995ae6244fbbc690679.
Windows Prepare passed 1569 tests, signed build, same-signer install and installed APK readback.
Accepted APK: v0.6.6-conversation-mvp-drive-handoff, code 57, SHA256 8E40801DDAF4F30E1AB14E310AFDD14AE4AF8B53B381468A916C0FDA916A3CB0.
Signer: f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239.

This verification adds only a fixed server configuration branch. It inherits provider-recovery one-create/no-reconnect rules, validates all historical bindings, and changes no provider, recommendation, navigation or accounting implementation.
The new fixed identity is ASRA-CONVERSATION-MVP-DRIVE-HANDOFF-20261011-ONE-SMOKE.
Its three activation fields bind the identity, exact backend source and accepted Android source separately.
Until activation, the existing consumed provider-recovery identity remains selected.

Deployment order:
1. Test and commit this support branch.
2. Deploy code only through the existing DEV stack; read back actual loader/compiler bytes and unchanged environment.
3. Windows VerifyInstalled: accepted APK custody/readback, existing eight rows unchanged, previous 117s identity consumed, new row absent, no new flags active.
4. Activate only the three new fields; read back exact source/code/config and unchanged old rows.
5. Check official provider status; release one Start while parked.
6. Collect once after the complete natural conversation or startup failure. Never reconnect/reset/reuse.

The new helper uses a separate ConversationMvpDriveHandoffSmoke marker directory.
All prior Windows marker directories and all historical ledger rows are retained.
Android is reused, not rebuilt or reinstalled, because its source and accepted bytes are unchanged.
The 219/33/100/155/117-second records and the inconclusive natural-flow startup failure remain unchanged.
No session has been authorized for release before these gates pass.

Actual Kakao/KNSDK guidance is required for MVP READY.
Production activation = NO. V1 complete = NO.
