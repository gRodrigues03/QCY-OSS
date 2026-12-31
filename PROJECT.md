# QCY OSS implementation notes

For setup, see [README.md](README.md). For development conventions, see [AGENTS.md](AGENTS.md). The upstream implementation originated in [QCYbutMOD](https://github.com/MrSpy00/QCYbutMOD) by mrSpy.

## Device discovery and protocol

- `ProductDatabase` loads the bundled catalog from `app/src/main/res/raw/products.json`. `DeviceCapabilities` describes controls available on each model. Settings supports automatic detection and a manual override.
- `BleConnectionManager` handles scan and connection lifecycle, serialized GATT operations, state queries, and readback. `QcyProtocol` owns command encoding and response decoding. Observations for Wuqi devices should not be generalized to every QCY model.
- `BatteryTracker` reconciles device and Android battery sources. The three-byte GATT battery characteristic `0008` provides independent earbud and case values where supported. Keep unavailable readings distinct from reported percentages.
- ANC mode and levels use `0x17`. `AncEchoGuard` protects recent state changes from stale hardware replies while allowing subsequent external changes.
- Touch mappings can be read from GATT characteristic `000D` and through `0x2B`. Confirm changes through readback because firmware may reject an assignment.
- The multipoint switch and paired-device listing use different requests. The `0x4D` list can time out on firmware that acknowledges the switch. An explicit empty response can clear the list. A timeout does not establish that there are no pairings.
- `PanelRepository` fetches and caches model and firmware panel metadata under the app’s private files directory. Keep cache naming and input handling covered by the existing tests.

## UI and audio

- The app uses Compose Material 3 with independent shading and accent choices. System insets are handled by the shared screen layouts. Predictive Back is configured in the navigation host.
- The fit test uses the bundled acoustic stimulus and phone microphone analysis where needed. A missing or weak recording should produce an inconclusive or failed result rather than a passing result.
- The hardware prompt-volume control adjusts the earbuds’ own prompts. Find My Earbuds can use a local acoustic signal and can send a firmware signal when the model supports it.
- App-generated TTS, Live Translation, and ambient noise monitoring were removed in this fork.

## Verification

The current JVM tests cover protocol frames, capability parsing, battery reconciliation, ANC echo handling, connection decisions, multipoint updates, fit-test analysis, and cache naming. Test results are build-specific. See [ADB_LIVE_TEST_NOTES.md](ADB_LIVE_TEST_NOTES.md) for earlier device observations and their limits.
