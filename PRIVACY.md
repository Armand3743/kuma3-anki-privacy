# Kuma3 Privacy (development)
Based on Kuma3 45-pre8; original upstream history and scheduler/backend are unchanged.

## Usage
In either study screen, tap the eye icon (or open the overflow menu and choose Image privacy). Select Off, Blur, or Hide. Tap an obscured image to reveal it. Your mode persists locally across sessions. New card content is obscured again.

Hide uses a blacked-out image area. In the eye-menu, select **Cover options → Choose cover image** to pick a picture from your phone; choose **Use black cover** to restore the default. The resized cover is stored locally. Switch to Hide mode to see it. This does not delete media or change note templates. The initial implementation targets HTML img elements, not CSS backgrounds, videos, canvas, or inline SVG. This is casual visual privacy, not a security guarantee.

## Build
Follow [RWKV.md](RWKV.md#build), using this fork's rwkv-privacy branch in place of the upstream app checkout. The custom Kuma3 Rust backend and SDK/NDK are still required. The [APK workflow](.github/workflows/privacy-apk.yml) pins backend commit `ac0f11f6be320e583ba6f8fa4ac58906220db05f` and its core submodule. It publishes `v0.1.0-beta.1` only after a successful ARM64 build and APK signature verification. The first beta is a debug-signed test build with a separate application ID (`com.ichi2.anki.privacy`) and collection folder (`Kuma3Privacy`). It does not update the original Kuma3 APK. Future beta updates may require reinstalling if the CI debug signing key changes. Sync and verify a full collection backup before testing.

## Verification checklist
Source integration committed; Android compilation and on-device testing are pending.
- Classic reviewer and new study screen: eye menu opens, selection persists.
- Off leaves images and links unchanged.
- Custom cover selection, reset, restart, and hiding/revealing images with different aspect ratios.
- Blur / Hide: first question, answer, next question, undo, rotation, restart, and dynamically loaded images.
- Reveal one image without exposing others or accidentally grading the card.
- Test tap gestures, linked images, image occlusion, typed answers, audio, fullscreen, whiteboard.
- Verify FSRS/RWKV, sync and ordinary reviews are unchanged.
