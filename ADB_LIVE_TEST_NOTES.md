# Historical Android device test notes

These observations come from the November 2026 testing sessions recorded for the upstream code. They are retained as troubleshooting context, not as verification of the current QCY OSS build. Tests used an Honor Magic running Android 16 and QCY MeloBuds Pro earbuds.

| Area | Observation |
| --- | --- |
| Battery | Direct GATT reads of `0008` returned separate earbud and case values. GATT readback and notification handling were checked after reconnection. |
| ANC | After both earbuds were worn, mode and transparency-level changes were read back. A stale `0x17` echo arrived during a transition and was ignored. Reports with the earbuds in the case were inconclusive. |
| Multipoint | The switch acknowledged `0x24`, but the firmware did not always answer the `0x4D` paired-device query. Toggling the switch occasionally coincided with a GATT disconnect, followed by reconnection. A causal link was not established. |
| Gestures | Mapping changes were verified with `000D` readback. Key IDs 7 and 8 appeared in hardware responses, though availability of long-press assignments depended on firmware and capability detection. |
| Fit test | Starting the firmware test did not always yield a result, including when the earbuds were docked. An absent result could not be counted as a pass. |
| Notification recovery | Resubscribing to GATT notifications restored updates after a period of silence. Intentional disconnection did not trigger automatic reconnection. |
| Panel metadata | A versioned cache entry was created and reused on a later launch. |

For new device tests, record the build, earbud model and firmware, Android version, and relevant state before and after the action. Avoid putting diagnostic logs with Bluetooth addresses into the repository.
