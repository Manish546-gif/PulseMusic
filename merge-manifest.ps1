$metrolistManifest = 'C:\Users\manis\Desktop\PulseMusic-main\app\src\main\AndroidManifest.xml'
$originalManifest = 'C:\Users\manis\Desktop\PulseMusic-main\app-backup-20261130-191621\src\main\AndroidManifest.xml'

$merged = [System.IO.File]::ReadAllText($metrolistManifest)

# Add original's unique permissions
$origPerms = @(
    'android.permission.ACCESS_COARSE_LOCATION',
    'android.permission.ACCESS_FINE_LOCATION',
    'android.permission.BLUETOOTH_CONNECT',
    'android.permission.BLUETOOTH',
    'android.permission.BLUETOOTH_ADMIN',
    'android.permission.REQUEST_INSTALL_PACKAGES',
    'android.permission.WRITE_SETTINGS'
)

foreach ($perm in $origPerms) {
    if ($merged -notmatch [Regex]::Escape($perm)) {
        $merged = $merged -replace '(<uses-permission android:name="android.permission.INTERNET" />)', "`$1`r`n    <uses-permission android:name=`"$perm`" />"
    }
}

# Add queries
if ($merged -notmatch 'android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL') {
    $query1 = @'
    <queries>
        <intent>
            <action android:name="android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL" />
        </intent>
    </queries>
'@
    $merged = $merged -replace '(</manifest>)', "$query1`$1"
}

if ($merged -notmatch 'android.intent.action.OPEN_DOCUMENT_TREE') {
    $query2 = @'
    <queries>
        <intent>
            <action android:name="android.intent.action.OPEN_DOCUMENT_TREE" />
        </intent>
    </queries>
'@
    $merged = $merged -replace '(</manifest>)', "$query2`$1"
}

# Update application attributes
$merged = $merged -replace 'android:label="\$\{appLabel\}"', 'android:label="@string/app_name"'
$merged = $merged -replace 'android:theme="@style/Theme.Pulse Music.Starting"', 'android:theme="@style/Theme.pulse"'

# Add Discord OAuth callback
if ($merged -notmatch 'DiscordOAuthCallbackActivity') {
    $discord = @'
        <activity
            android:name="com.pulsemusic.android.discord.DiscordOAuthCallbackActivity"
            android:exported="true"
            android:launchMode="singleTop"
            android:noHistory="true">
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="pulse-auth" />
            </intent-filter>
        </activity>
'@
    $merged = $merged -replace '(</application>)', "$discord`$1"
}

# Add Cast options provider
if ($merged -notmatch 'CastOptionsProvider') {
    $cast = @'
        <meta-data
            android:name="com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME"
            android:value="com.pulsemusic.android.cast.CastOptionsProvider" />
        <service
            android:name="com.google.android.gms.cast.framework.ReconnectionService"
            android:exported="false"
            android:process=":reconnection_service" />
'@
    $merged = $merged -replace '(</application>)', "$cast`$1"
}

# Add MusicRecognizerWidgetReceiver
if ($merged -notmatch 'MusicRecognizerWidgetReceiver') {
    $widget = @'
        <receiver
            android:name="com.pulsemusic.android.widget.MusicRecognizerWidgetReceiver"
            android:exported="true"
            android:label="@string/widget_recognizer_name">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
                <action android:name="com.pulsemusic.android.widget.recognizer.TAP_MIC" />
                <action android:name="com.pulsemusic.android.widget.recognizer.UPDATE" />
                <action android:name="com.pulsemusic.android.widget.recognizer.RESET" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/recognizer_widget_info" />
        </receiver>
        <service
            android:name="com.pulsemusic.android.widget.MusicRecognizerWidgetService"
            android:exported="false"
            android:foregroundServiceType="microphone" />
        <service
            android:name="com.pulsemusic.android.recognition.RecognitionForegroundService"
            android:exported="false"
            android:foregroundServiceType="microphone" />
'@
    $merged = $merged -replace '(</application>)', "$widget`$1"
}

# Add Quick Settings tile
if ($merged -notmatch 'MusicRecognizerTileService') {
    $qs = @'
        <service
            android:name="com.pulsemusic.android.quicksettings.MusicRecognizerTileService"
            android:label="@string/qs_tile_music_recognizer"
            android:icon="@drawable/ic_qs_pulse_logo"
            android:exported="true"
            android:permission="android.permission.BIND_QUICK_SETTINGS_TILE">
            <intent-filter>
                <action android:name="android.service.quicksettings.action.QS_TILE" />
            </intent-filter>
            <meta-data
                android:name="android.service.quicksettings.ACTIVE_TILE"
                android:value="true" />
        </service>
'@
    $merged = $merged -replace '(</application>)', "$qs`$1"
}

# Add RecognitionLaunchActivity
if ($merged -notmatch 'RecognitionLaunchActivity') {
    $recog = @'
        <activity
            android:name="com.pulsemusic.android.recognition.RecognitionLaunchActivity"
            android:excludeFromRecents="true"
            android:exported="false"
            android:launchMode="singleTask"
            android:noHistory="true"
            android:theme="@style/Theme.Pulse.Transparent" />
'@
    $merged = $merged -replace '(</application>)', "$recog`$1"
}

# Add WidgetActionReceiver
if ($merged -notmatch 'WidgetActionReceiver') {
    $wa = @'
        <receiver
            android:name="com.pulsemusic.android.widget.WidgetActionReceiver"
            android:exported="false" />
'@
    $merged = $merged -replace '(</application>)', "$wa`$1"
}

# Update FileProvider
$merged = $merged -replace '\$\{applicationId\}\.fileprovider', '${applicationId}.FileProvider'
$merged = $merged -replace '@xml/file_provider_paths', '@xml/provider_paths'

# Write
[System.IO.File]::WriteAllText($metrolistManifest, $merged, [System.Text.Encoding]::UTF8)
"Merged AndroidManifest.xml complete"