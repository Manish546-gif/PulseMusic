$repo = 'C:\Users\manis\Desktop\PulseMusic-main\metrolist-rebranded'
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Replace-InFile($path, $old, $new) {
    if (Test-Path $path) {
        $content = [System.IO.File]::ReadAllText($path)
        $newContent = $content.Replace($old, $new)
        if ($newContent -ne $content) {
            [System.IO.File]::WriteAllText($path, $newContent, $utf8)
            return $true
        }
    }
    return $false
}

function Replace-RegexInFile($path, $pattern, $replacement) {
    if (Test-Path $path) {
        $content = [System.IO.File]::ReadAllText($path)
        $newContent = $content -replace $pattern, $replacement
        if ($newContent -ne $content) {
            [System.IO.File]::WriteAllText($path, $newContent, $utf8)
            return $true
        }
    }
    return $false
}

# Android
Replace-RegexInFile "$repo\androidApp\build.gradle.kts" 'namespace\s*=\s*"com\.metrolist\.\w+"' 'namespace = "com.pulsemusic.android"'
Replace-RegexInFile "$repo\androidApp\build.gradle.kts" 'applicationId\s*=\s*"com\.metrolist\.\w+"' 'applicationId = "com.pulsemusic.app"'
Replace-InFile "$repo\androidApp\src\main\AndroidManifest.xml" 'com.metrolist' 'com.pulsemusic'
Replace-InFile "$repo\androidApp\src\main\AndroidManifest.xml" 'Metrolist' 'Pulse Music'

Get-ChildItem "$repo\androidApp\src\main\res\values*" -Recurse -File -Include strings.xml -ErrorAction SilentlyContinue | ForEach-Object {
    Replace-InFile $_.FullName 'Metrolist' 'Pulse Music'
}

# Desktop
Replace-RegexInFile "$repo\desktopApp\build.gradle.kts" 'namespace\s*=\s*"com\.metrolist\.\w+"' 'namespace = "com.pulsemusic.desktop"'

# Shared strings - main English strings.xml
$strings = "$repo\shared\src\commonMain\composeResources\values\strings.xml"
if (Test-Path $strings) {
    $content = [System.IO.File]::ReadAllText($strings)
    $content = $content -replace '(?<=<string name="app_name"[^>]*>)Metrolist(?=</string>)', 'Pulse Music'
    $content = $content -replace '(?<=<string name="account_menu_license"[^>]*>)GPL-3.0 MetrolistGroup(?=</string>)', 'GPL-3.0 Pulse Music (based on Metrolist)'
    $content = $content -replace '(?<=<string name="credits_license_desc"[^>]*>)Metrolist is licensed under GPL-3.0(?=</string>)', 'Pulse Music is based on Metrolist and licensed under GPL-3.0'
    $content = $content -replace '(?<=<string name="account_menu_title"[^>]*>)Metrolist-KMP \(%1\$s\)(?=</string>)', 'Pulse Music (%1$s)'
    $content = $content -replace '(?<=<string name="backup_filename_prefix"[^>]*>)metrolist-backup(?=</string>)', 'pulsemusic-backup'
    $content = $content -replace '(?<=<string name="settings_about_title"[^>]*>)About Metrolist(?=</string>)', 'About Pulse Music'
    $content = $content -replace '(?<=<string name="support_prompt_message"[^>]*>)Support Metrolist\'s development(?=</string>)', "Support Pulse Music's development"
    $content = $content -replace '(?<=<string name="discord_listen_to_metrolist"[^>]*>)Listen to Metrolist(?=</string>)', 'Listen to Pulse Music'
    $content = $content -replace '(?<=<string name="discord_button2_text_default"[^>]*>)Visit Metrolist(?=</string>)', 'Visit Pulse Music'
    $content = $content -replace '(?<=<string name="wrapped"[^>]*>)Metrolist Wrapped(?=</string>)', 'Pulse Music Wrapped'
    $content = $content -replace '(?<=<string name="crash_report_subject"[^>]*>)Metrolist crash report(?=</string>)', 'Pulse Music crash report'
    $content = $content -replace '(?<=<string name="classic_recommendations_desc"[^>]*>).*?like Metrolist 13.*?(?=</string>)', 'Build Quick picks from your own listening history and play your personal YouTube up next in order, like the classic Metrolist behavior'
    $content = $content -replace '(?<=<string name="onboarding_migration_description"[^>]*>).*?standalone Metrolist database.*?(?=</string>)', 'We found a standalone Metrolist database. Migrate playlists, history, likes, and library data in place. You can recover the original database if migration fails.'
    $content = $content -replace '(?<=<string name="onboarding_crash_reports_title"[^>]*>)Help improve Metrolist(?=</string>)', 'Help improve Pulse Music'
    $content = $content -replace '(?<=<string name="database_downgrade"[^>]*>).*?Metrolist.*?(?=</string>)', 'Database downgrades are never supported because they would cause data loss. Install the newer version of Pulse Music again.'
    $content = $content -replace '(?<=<string name="updates_no_updates"[^>]*>)Metrolist is up to date(?=</string>)', 'Pulse Music is up to date'
    $content = $content -replace '(?<=<string name="updates_version"[^>]*>)Metrolist version(?=</string>)', 'Pulse Music version'
    $content = $content -replace '(?<=<string name="updates_available_title"[^>]*>)Metrolist %1\$s is available(?=</string>)', 'Pulse Music %1$s is available'
    $content = $content -replace '(?<=<string name="updates_notification_title"[^>]*>)Metrolist %1\$s is ready(?=</string>)', 'Pulse Music %1$s is ready'
    $content = $content -replace '(?<=<string name="updates_release_notes_title"[^>]*>)What\'s new in Metrolist %1\$s(?=</string>)', "What's new in Pulse Music %1\$s"
    $content = $content -replace '(?<=<string name="menu_about_metrolist"[^>]*>)About Metrolist(?=</string>)', 'About Pulse Music'
    $content = $content -replace '(?<=<string name="backup_picker_title"[^>]*>)Restore Metrolist backup(?=</string>)', 'Restore Pulse Music backup'
    $content = $content -replace '(?<=<string name="create_backup_dialog_title"[^>]*>)Create Metrolist backup(?=</string>)', 'Create Pulse Music backup'
    $content = $content -replace '(?<=<string name="onboarding_backup_picker_title"[^>]*>)Restore Metrolist backup(?=</string>)', 'Restore Pulse Music backup'
    $content = $content -replace '(?<=<string name="restore_backup_desc"[^>]*>).*?Metrolist backup.*?(?=</string>)', 'Import an Android or desktop Pulse Music backup and restart'
    $content = $content -replace '(?<=<string name="restoring_backup"[^>]*>).*?Metrolist will restart.*?(?=</string>)', "Restoring your backup.`nPulse Music will restart automatically."
    $content = $content -replace '(?<=<string name="settings_check_releases_summary"[^>]*>).*?Metrolist release.*?(?=</string>)', 'Check GitHub for a newer Pulse Music release'
    $content = $content -replace '(?<=<string name="ai_setup_account_description"[^>]*>).*?Metrolist.*?(?=</string>)', 'OpenRouter connects Pulse Music to AI models that translate lyrics.'
    $content = $content -replace '(?<=<string name="side_menu_welcome"[^>]*>)Welcome to Metrolist(?=</string>)', 'Welcome to Pulse Music'
    $content = $content -replace '(?<=<string name="tap_to_play"[^>]*>)Tap to open Metrolist(?=</string>)', 'Tap to open Pulse Music'
    [System.IO.File]::WriteAllText($strings, $content, $utf8)
    "Updated main strings.xml"
}

# URLs
Replace-InFile "$repo\shared\src\commonMain\kotlin\com\pulsemusic\shared\update\LatestRelease.kt" 'https://api.github.com/repos/MetrolistGroup/Metrolist/releases/latest' 'https://api.github.com/repos/Manish546-gif/PulseMusic/releases/latest'
Replace-InFile "$repo\shared\src\commonMain\kotlin\com\pulsemusic\shared\discord\DiscordDefaults.kt" 'metrolist-auth' 'pulse-auth'
Replace-InFile "$repo\shared\src\commonMain\kotlin\com\pulsemusic\shared\listentogether\ListenTogetherInvitation.kt" 'metrolist.cc' 'pulsemusicapp.vercel.app'
Replace-InFile "$repo\shared\src\commonMain\kotlin\com\pulsemusic\shared\listentogether\ListenTogetherManager.kt" 'metrolist.cc' 'pulsemusicapp.vercel.app'

"Android, desktop, and shared strings rebranding done."