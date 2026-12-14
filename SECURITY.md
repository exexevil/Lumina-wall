# Security & Privacy Policy

## On-Device Privacy Model

- **Local Photos Stay Local:** `MediaStorePhotoSource` and `LocalSyncRepository` read image metadata and streams exclusively on the user's device. Personal photos are never uploaded to external servers.
- **Non-Destructive Processing:** `BlurEngine` reads source URIs read-only and saves blurred copies as new JPEG files in `Pictures/Lumina`.
- **Minimal Permissions:** Lumina uses `READ_MEDIA_IMAGES` / `READ_MEDIA_VISUAL_USER_SELECTED` (with Android Photo Picker support) strictly for local wallpaper discovery, `SET_WALLPAPER` for applying wallpapers, and `INTERNET` solely for the **Online** gallery tab.

## Secrets & Build Hygiene

- Signing keystores (`debug.keystore`, `*.jks`) and `.env` files are excluded via `.gitignore`.
- CI release signing reads credentials exclusively from encrypted GitHub Actions secrets (`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) and cleans up temporary keystores on job exit.

## Reporting a Vulnerability

If you discover a security or privacy issue in Lumina, please do **not** publish exploit details in a public pull request. Instead, open a concise report via the repository's [GitHub Issues](https://github.com/exexevil/Lumina-wall/issues) without sensitive data or reach out directly to the repository owner (`exexevil`).
