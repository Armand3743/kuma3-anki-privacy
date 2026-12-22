# Kuma3 Privacy (development)
Based on Kuma3 45-pre8; original upstream history and scheduler/backend are unchanged.

## Usage
In either study screen, tap the eye icon (or open the overflow menu and choose Image privacy). Select Off, Blur, or Hide. Tap an obscured image to reveal it. Your mode persists locally across sessions. New card content is obscured again.

Hide uses a blacked-out image area; it does not delete media or change note templates. The initial implementation targets HTML img elements, not CSS backgrounds, videos, canvas, or inline SVG. This is casual visual privacy, not a security guarantee.

## Build
Follow [RWKV.md](RWKV.md#build), using this fork's rwkv-privacy branch in place of the upstream app checkout. The custom Kuma3 Rust backend and SDK/NDK are still required. Use the same backend/core versions as the upstream build. The resulting debug APK may be signed differently from the installed Kuma3 APK, so sync and verify a full collection backup before installing or uninstalling anything.

## Verification checklist
Source integration committed; Android compilation and on-device testing are pending.
- Classic reviewer and new study screen: eye menu opens, selection persists.
- Off leaves images and links unchanged.
- Blur / Hide: first question, answer, next question, undo, rotation, restart, and dynamically loaded images.
- Reveal one image without exposing others or accidentally grading the card.
- Test tap gestures, linked images, image occlusion, typed answers, audio, fullscreen, whiteboard.
- Verify FSRS/RWKV, sync and ordinary reviews are unchanged.
