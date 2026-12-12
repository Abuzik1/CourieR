Add-Type -AssemblyName System.Drawing

function C([string]$hex) {
    return [System.Drawing.ColorTranslator]::FromHtml($hex)
}

function Fill($bmp, [int]$x, [int]$y, [int]$w, [int]$h, $color) {
    for ($i = 0; $i -lt $w; $i++) {
        for ($j = 0; $j -lt $h; $j++) {
            $bmp.SetPixel($x + $i, $y + $j, $color)
        }
    }
}

function Px($bmp, [int]$x, [int]$y, $color) {
    $bmp.SetPixel($x, $y, $color)
}

function New-BagTexture([string]$path, [string]$body, [string]$dark, [string]$light, [string]$flap) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.Dispose()

    $outline = C '#2F2F2F'
    $handle = C '#7A5230'
    $handleDark = C '#5A3A20'
    $buckle = C '#D4AF37'
    $buckleDark = C '#8A6D1F'
    $white = C '#FFFFFF'
    $red = C '#E53935'
    $bodyC = C $body
    $darkC = C $dark
    $lightC = C $light
    $flapC = C $flap

    # rounded body silhouette
    Fill $bmp 4 4 8 11 $outline
    Fill $bmp 3 5 10 9 $outline
    Fill $bmp 5 5 7 10 $bodyC
    Fill $bmp 4 6 8 8 $bodyC
    Fill $bmp 4 12 8 2 $darkC
    Fill $bmp 11 6 1 7 $darkC
    Fill $bmp 4 6 1 7 $lightC

    # top handle
    Fill $bmp 6 1 4 2 $handle
    Fill $bmp 5 2 1 3 $handleDark
    Fill $bmp 10 2 1 3 $handleDark

    # flap with hook-and-loop strip
    Fill $bmp 4 6 8 4 $flapC
    Fill $bmp 4 9 8 1 $outline
    Fill $bmp 5 7 6 1 $lightC
    Fill $bmp 6 8 4 1 $darkC

    # buckle and thermometer
    Fill $bmp 7 10 2 2 $buckleDark
    Px $bmp 7 10 $buckle
    Px $bmp 8 11 $buckle
    Px $bmp 8 6 $white
    Px $bmp 8 7 $white
    Px $bmp 8 8 $red

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

function New-BagEntityTexture([string]$path, [string]$body, [string]$dark, [string]$light, [string]$flap) {
    $bmp = New-Object System.Drawing.Bitmap 64, 64
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.Dispose()

    $outline = C '#262626'
    $bodyC = C $body
    $darkC = C $dark
    $lightC = C $light
    $flapC = C $flap
    $buckle = C '#D4AF37'
    $buckleDark = C '#8A6D1F'
    $strap = C '#5B4636'
    $strapLight = C '#7A5F49'
    $white = C '#FFFFFF'
    $red = C '#E53935'

    # main cube: 12 x 12 x 5 at texOffs(0,0)
    # visible rear face (+Z) occupies 22..34 x 5..17
    Fill $bmp 22 5 12 12 $bodyC
    Fill $bmp 22 5 12 1 $outline
    Fill $bmp 22 16 12 1 $outline
    Fill $bmp 22 5 1 12 $outline
    Fill $bmp 33 5 1 12 $outline
    Fill $bmp 23 12 10 3 $darkC
    Fill $bmp 23 6 1 6 $lightC

    # side faces and top/bottom
    Fill $bmp 5 5 12 12 $darkC
    Fill $bmp 5 5 12 1 $outline
    Fill $bmp 5 16 12 1 $outline
    Fill $bmp 0 5 5 12 $darkC
    Fill $bmp 17 5 5 12 $darkC
    Fill $bmp 5 0 12 5 $outline
    Fill $bmp 17 0 12 5 $darkC

    # seams on the rear face
    Fill $bmp 23 13 10 1 $lightC
    Fill $bmp 23 14 10 1 $darkC
    Fill $bmp 26 6 4 1 $darkC

    # flap box (12 x 4 x 1) at texOffs(0,18); rear face 14..26 x 19..23
    Fill $bmp 0 18 26 5 $flapC
    Fill $bmp 14 19 12 4 $flapC
    Fill $bmp 14 19 12 1 $outline
    Fill $bmp 14 22 12 1 $outline
    Fill $bmp 14 19 1 4 $outline
    Fill $bmp 25 19 1 4 $outline
    Fill $bmp 15 20 10 1 $lightC
    Fill $bmp 15 21 10 1 $darkC

    # buckle in the flap centre
    Fill $bmp 19 20 2 2 $buckleDark
    Px $bmp 19 20 $buckle
    Px $bmp 20 21 $buckle

    # thermometer on the flap
    Px $bmp 22 20 $white
    Px $bmp 22 21 $red

    # straps: 2 x 10 x 1 boxes at texOffs(0,26) and (8,26)
    Fill $bmp 0 26 6 11 $strap
    Fill $bmp 8 26 6 11 $strap
    Fill $bmp 4 27 2 10 $strap
    Fill $bmp 4 27 1 10 $strapLight
    Fill $bmp 12 27 2 10 $strap
    Fill $bmp 12 27 1 10 $strapLight
    Fill $bmp 4 31 2 1 $outline
    Fill $bmp 12 31 2 1 $outline

    # handle: 4 x 1 x 2 at texOffs(0,40); rear face 8..12 x 42..43
    Fill $bmp 0 40 12 3 $strap
    Fill $bmp 8 42 4 1 $strap
    Fill $bmp 8 43 4 1 $strapLight

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

function New-GuiTexture([string]$path) {
    $bmp = New-Object System.Drawing.Bitmap 176, 198
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.Dispose()

    $bg = C '#C6C6C6'
    $black = C '#000000'
    $white = C '#FFFFFF'
    $dark = C '#555555'
    $slot = C '#8B8B8B'
    $slotDark = C '#373737'
    $panel = C '#B8B8B8'

    Fill $bmp 0 0 176 198 $bg
    for ($i = 0; $i -lt 176; $i++) {
        Px $bmp $i 0 $black
        Px $bmp $i 197 $black
    }
    for ($j = 0; $j -lt 198; $j++) {
        Px $bmp 0 $j $black
        Px $bmp 175 $j $black
    }
    for ($i = 1; $i -lt 175; $i++) {
        Px $bmp $i 1 $white
        Px $bmp $i 196 $dark
    }
    for ($j = 1; $j -lt 197; $j++) {
        Px $bmp 1 $j $white
        Px $bmp 174 $j $dark
    }

    # compact order summary panel
    Fill $bmp 7 56 162 38 $panel
    for ($i = 0; $i -lt 162; $i++) {
        Px $bmp (7 + $i) 56 $slotDark
        Px $bmp (7 + $i) 93 $white
    }
    for ($j = 0; $j -lt 38; $j++) {
        Px $bmp 7 (56 + $j) $slotDark
        Px $bmp 168 (56 + $j) $white
    }

    $slots = @(
        @(62, 18), @(80, 18), @(98, 18),
        @(62, 36), @(80, 36), @(98, 36)
    )
    for ($row = 0; $row -lt 3; $row++) {
        for ($col = 0; $col -lt 9; $col++) {
            $slots += ,@((8 + $col * 18), (118 + $row * 18))
        }
    }
    for ($col = 0; $col -lt 9; $col++) {
        $slots += ,@((8 + $col * 18), 176)
    }

    foreach ($entry in $slots) {
        $x = [int]$entry[0]
        $y = [int]$entry[1]
        Fill $bmp ($x - 1) ($y - 1) 18 18 $slot
        for ($i = 0; $i -lt 18; $i++) {
            Px $bmp ($x - 1 + $i) ($y - 1) $slotDark
            Px $bmp ($x - 1) ($y - 1 + $i) $slotDark
            Px $bmp ($x - 1 + $i) ($y + 16) $white
            Px $bmp ($x + 16) ($y - 1 + $i) $white
        }
        Fill $bmp $x $y 16 16 $slot
    }

    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

function New-TintedGuiTexture([string]$sourcePath, [string]$targetPath, [string]$tintHex) {
    $source = [System.Drawing.Image]::FromFile($sourcePath)
    $bmp = New-Object System.Drawing.Bitmap $source.Width, $source.Height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.DrawImage($source, 0, 0)
    $g.Dispose()
    $source.Dispose()

    $tint = C $tintHex
    for ($x = 0; $x -lt $bmp.Width; $x++) {
        for ($y = 0; $y -lt $bmp.Height; $y++) {
            $p = $bmp.GetPixel($x, $y)
            if ($p.A -eq 0) { continue }
            $r = [int]($p.R * $tint.R / 255)
            $green = [int]($p.G * $tint.G / 255)
            $b = [int]($p.B * $tint.B / 255)
            $bmp.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($p.A, $r, $green, $b))
        }
    }

    $bmp.Save($targetPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

$root = Split-Path -Parent $PSScriptRoot
$itemDir = Join-Path $root 'src\main\resources\assets\thermobag\textures\item'
$guiDir = Join-Path $root 'src\main\resources\assets\thermobag\textures\gui'
$entityDir = Join-Path $root 'src\main\resources\assets\thermobag\textures\entity'
New-Item -ItemType Directory -Force -Path $itemDir | Out-Null
New-Item -ItemType Directory -Force -Path $guiDir | Out-Null
New-Item -ItemType Directory -Force -Path $entityDir | Out-Null

New-BagTexture (Join-Path $itemDir 'white_thermo_bag.png') '#F2F2F2' '#BDBDBD' '#FFFFFF' '#E0E0E0'
New-BagTexture (Join-Path $itemDir 'red_thermo_bag.png') '#C0392B' '#8E2A20' '#E05A4A' '#A93226'
New-BagTexture (Join-Path $itemDir 'yellow_thermo_bag.png') '#E6B800' '#B38F00' '#FFD633' '#CC9E00'

New-BagEntityTexture (Join-Path $entityDir 'white_thermo_bag.png') '#F2F2F2' '#BDBDBD' '#FFFFFF' '#E0E0E0'
New-BagEntityTexture (Join-Path $entityDir 'red_thermo_bag.png') '#C0392B' '#8E2A20' '#E05A4A' '#A93226'
New-BagEntityTexture (Join-Path $entityDir 'yellow_thermo_bag.png') '#E6B800' '#B38F00' '#FFD633' '#CC9E00'

New-GuiTexture (Join-Path $guiDir 'thermo_bag.png')
New-TintedGuiTexture (Join-Path $guiDir 'thermo_bag.png') (Join-Path $guiDir 'thermo_bag_red.png') '#E53935'
New-TintedGuiTexture (Join-Path $guiDir 'thermo_bag.png') (Join-Path $guiDir 'thermo_bag_yellow.png') '#FFD835'

Write-Host 'Textures generated.'
