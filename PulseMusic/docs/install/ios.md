# Install on iOS and iPadOS

## Requirements and download

Use iOS or iPadOS 17 or later. Get the unsigned IPA from [Pulse Music releases](https://github.com/Manish546-gif/PulseMusic/releases) and [verify its checksum](README.md#verify-a-download). Sign it for your device before installation.

## Sideloading

Follow your tool's setup and refresh instructions. Its OS support and signing limits can change:

- [AltStore Classic](https://faq.altstore.io/altstore-classic/how-to-install-altstore-windows), with [macOS setup](https://faq.altstore.io/altstore-classic/how-to-install-altstore-macos).
- [SideStore](https://docs.sidestore.io/docs/installation/prerequisites).
- [Sideloadly](https://sideloadly.io/faq.html).
- [TrollStore](https://github.com/opa334/TrollStore), only where its supported OS versions overlap this app's minimum.

Use the same signing account and resulting bundle ID for updates. Check the expiry shown by the tool and refresh before it expires. Refresh renews signing; download a new IPA separately to update Pulse Music. Keep pairing files private.

Pulse Music does not currently publish an AltStore or SideStore source. Check the releases page for updates.

## Signing and links

The source bundle ID is `com.manish546.pulsemusic`. Tools may rewrite it. The Xcode project defines the app and a WidgetKit extension. Both use the app group `group.com.manish546.pulsemusic` to share playback state. Re-sign both binaries with the same app group.

The app retains the existing Associated Domains and URL schemes for compatibility with shared links. A signing profile may omit Associated Domains; do not assume HTTPS invitations work after re-signing. See [invitation delivery](../listen-together.md#invitation-links).

For provisioning errors, record the entitlement named by the tool. Use a signing profile that includes the app group entitlement; do not remove the widget, app group or frameworks to bypass signing failures.

## Verify, update and uninstall

Open the app, check its version, play audio, lock the device and test system controls. Verify sign-in after reopening. Check one manual signing refresh before relying on background refresh.

Export a [backup](README.md#before-updating-or-uninstalling), then install the newer verified IPA through the same tool/account/ID. Deleting the app removes local data. Follow the tool's uninstall instructions, including removal through TrollStore when applicable.

If installation succeeds but startup fails, report the app version, OS, device and signing tool. For expiry, pairing or provisioning failures, use the tool's support guide and retain its error log.
