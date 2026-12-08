# Changelog
## v1.7.1-beta2 (2026/11/29)
### feat
- Added a setting to toggle automatic server connection upon joining a singleplayer world (#53)
- Added death state synchronization so ghost players play the vanilla death animation and remain visibly downed until respawn (#70)
- Added TLS (`wss://`) connection support for encrypted communication, including TLS-terminating reverse proxy setups such as Nginx (#126)
- Redesigned the configuration screen UX:
  - Unified protocol selection into the Server URL field (`ws://` or `wss://`; defaults to `ws://` when omitted) with real-time input validation
  - Added live connection status display (`Connected` / `Connecting...` / `Disconnected` with error details) and consolidated connection controls at the top of the screen
  - Added automatic reconnection when saving modified connection settings while in a singleplayer world
  - Improved Japanese and English labels, error messages, and tooltips
- Expanded toast notifications for connection events:
  - Added cause-specific failure toasts (authentication failure, TLS/certificate error, server unreachable, protocol version mismatch, invalid URL, etc.)
  - Added a notification toast when unexpectedly disconnected from the server during a session

### fix
- Removed ghost player collision and interaction interference (block placement/breaking, projectiles such as arrows/tridents, entity pushing, and F3+B debug hitboxes) (#42)
- Omitted server URLs/addresses from toast notifications to prevent accidental exposure during streaming or screen sharing

## ⚠️ IMPORTANT NOTICE

* **Server Compatibility:** Requires **Ghost Mod Server `v1.7.x`**. Mod and Server must share the same `X.Y` version (not compatible with `v1.6.x` or earlier).
