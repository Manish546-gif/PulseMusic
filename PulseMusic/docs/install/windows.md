# Install on Windows

## Requirements and download

Use Windows 10 or later on x64. Download the portable ZIP from [Pulse Music releases](https://github.com/Manish546-gif/PulseMusic/releases). The x64 package is a native executable that needs no Java; the ARM64 package includes Java. Login requires Microsoft Edge WebView2 Runtime.

## Install and verify

1. [Verify the checksum](README.md#verify-a-download).
2. Extract the complete portable ZIP to a writable directory.
3. Launch Pulse Music and check playback and login.
4. Restart and confirm that saved credentials return.

Keep the extracted runtime and helper files with the executable. A portable ZIP does not register an installed application or Start Menu entry.

Pulse Music does not currently publish a Scoop bucket. Use the installer or portable ZIP from the Pulse Music releases page.

## Update and uninstall

Back up first. Replace the extracted directory after quitting to update. See [desktop updates](../desktop.md#updates-and-restore).

For portable copies, delete the extracted directory and shortcuts. Profile data and music outside it can remain. Sign out first if removing saved credentials.

## Common problems

Confirm the source and checksum before allowing a blocked download. Do not disable Windows security globally. For failed login, check WebView2 Runtime and the bundled helper. Include the [desktop log](../desktop.md#logs-and-profiling) in a failure report.
