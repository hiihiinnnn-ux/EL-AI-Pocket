# Architecture

Two native applications share visual tokens and a future mobile contract; neither embeds a model-provider key. M0 is intentionally read-only against the existing EL.ai backend.

- iOS SwiftUI: responsive layout based on actual available width; compact and expanded previews; system Reduce Motion.
- Android Compose: responsive layout with manual rear-display preview; DisplayManager presentation-category discovery. No private API, Shizuku, root, or forced display launch.
- Public service readiness: GET https://elsai.space/api/health, HTTP 200 indicates readiness only, not real inference. Non-200 and connectivity failures are distinct. No credentials sent.
- Existing EL.ai web login/chat stay in the system browser. The existing same-origin cookie API is not a native API. Partner bearer sessions are separately scoped and not reused.
- M2 requires a separately approved mobile API contract and staged tests; existing production limits and identity ownership must remain authoritative.

The compact and rear previews are generic dimensions, not certified device specifications. Use actual hardware and vendor documentation to verify display IDs, lifecycle, input, refresh, cutouts and permission behavior. Never claim physical display support on emulator evidence alone.
