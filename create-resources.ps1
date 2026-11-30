# Create missing drawable resources
$drawablesDir = 'C:\Users\manis\Desktop\PulseMusic-main\app\src\main\res\drawable'
if (-not (Test-Path $drawablesDir)) { New-Item -ItemType Directory -Path $drawablesDir -Force | Out-Null }

# Create ic_qs_pulse_logo.xml (vector drawable for quick settings tile)
$qsLogo = @'
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFEA3829"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8zM12,6c-2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4 -1.79,-4 -4,-4zM12,14c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2z" />
</vector>
'@
[System.IO.File]::WriteAllText((Join-Path $drawablesDir 'ic_qs_pulse_logo.xml'), $qsLogo, [System.Text.Encoding]::UTF8)
"Created ic_qs_pulse_logo.xml"

# Create ic_widget_mic.xml
$micXml = @'
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,14c1.66,0 3,-1.34 3,-3V5c0,-1.66 -1.34,-3 -3,-3S9,3.34 9,5v6c0,1.66 1.34,3 3,3zm5.3,-3c0,3 -2.54,5.1 -5.3,5.1S6.7,14.1 6.7,11H5.1c0,4 3.41,7.2 7.9,7.2s7.9,-3.2 7.9,-7.2h-1.6zM12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9 9,-4.03 9,-9c0,-2.35 -1.03,-4.48 -2.68,-5.98L12,3z" />
</vector>
'@
[System.IO.File]::WriteAllText((Join-Path $drawablesDir 'ic_widget_mic.xml'), $micXml, [System.Text.Encoding]::UTF8)
"Created ic_widget_mic.xml"

# Add missing strings to strings.xml
$valuesDir = 'C:\Users\manis\Desktop\PulseMusic-main\app\src\main\res\values'
$stringsFile = Join-Path $valuesDir 'strings.xml'
if (Test-Path $stringsFile) {
    $content = [System.IO.File]::ReadAllText($stringsFile)
    $required = @{
        'widget_recognizer_name' = 'Music Recognizer'
        'qs_tile_music_recognizer' = 'Music Recognizer'
        'widget_music_player' = 'Music Player'
        'widget_turntable' = 'Turntable'
        'widget_expressive_player' = 'Expressive Player'
        'playlists' = 'Playlists'
        'recognize_music' = 'Recognize Music'
        'app_name' = 'Pulse Music'
    }
    $needUpdate = $false
    foreach ($kvp in $required.GetEnumerator()) {
        $name = $kvp.Key
        $value = $kvp.Value
        if ($content -notmatch "name=`"$name`"") {
            $content += "`r`n    <string name=`"$name`">$value</string>"
            $needUpdate = $true
            "Added string: $name"
        }
    }
    if ($needUpdate) {
        $content = $content -replace '(</resources>)', "`r`n`$1"
        [System.IO.File]::WriteAllText($stringsFile, $content, [System.Text.Encoding]::UTF8)
        "Added missing strings"
    }
}

# Create ic_qs_pulse_logo.png in mipmap directories
Add-Type -AssemblyName System.Drawing
$srcIcon = 'C:\Users\manis\Desktop\PulseMusic-main\assets\Pulse-new.png'
function Resize-Icon($source, $dest, $size) {
    $img=[System.Drawing.Image]::FromFile($source)
    try {
        $bmp=New-Object System.Drawing.Bitmap($size,$size,[System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        try {
            $g=[System.Drawing.Graphics]::FromImage($bmp)
            try {
                $g.Clear([System.Drawing.Color]::Transparent)
                $g.InterpolationMode=[System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                $g.DrawImage($img,0,0,$size,$size)
            } finally { $g.Dispose() }
            $bmp.Save($dest,[System.Drawing.Imaging.ImageFormat]::Png)
        } finally { $bmp.Dispose() }
    } finally { $img.Dispose() }
}
$mipmaps = @(
    @{dir='mipmap-mdpi'; size=48},
    @{dir='mipmap-hdpi'; size=72},
    @{dir='mipmap-xhdpi'; size=96},
    @{dir='mipmap-xxhdpi'; size=144},
    @{dir='mipmap-xxxhdpi'; size=192}
)
foreach ($m in $mipmaps) {
    $dir = Join-Path 'C:\Users\manis\Desktop\PulseMusic-main\app\src\main\res' $m.dir
    if (Test-Path $dir) {
        Resize-Icon $srcIcon (Join-Path $dir 'ic_qs_pulse_logo.png') $m.size
        "Created $($m.dir)/ic_qs_pulse_logo.png"
    }
}

"Resources ready"