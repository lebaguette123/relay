
param(
    [string]$ProjectRoot = (Get-Location).Path,
    [string]$OutputPath = (Join-Path (Get-Location).Path "relay-ui-inspection.txt")
)

$ErrorActionPreference = "Stop"

$ExcludedDirectories = @(
    ".git",
    ".gradle",
    ".idea",
    ".kotlin",
    "build",
    "node_modules",
    "bin",
    "obj",
    "out",
    "target"
)

function Get-ProjectTree {
    param([string]$Path)

    foreach ($item in (Get-ChildItem -LiteralPath $Path -Force -ErrorAction SilentlyContinue)) {
        $item

        if (
            $item.PSIsContainer -and
            $item.Name -notin $ExcludedDirectories
        ) {
            Get-ProjectTree -Path $item.FullName
        }
    }
}

$ProjectRoot = (Resolve-Path $ProjectRoot).Path

Write-Host "Inspecting Relay project..." -ForegroundColor Cyan

$allItems = @(Get-ProjectTree -Path $ProjectRoot)

$commonMainDirs = @(
    $allItems | Where-Object {
        $_.PSIsContainer -and $_.Name -eq "commonMain"
    }
)

if ($commonMainDirs.Count -eq 0) {
    Write-Error "Could not locate a commonMain directory. Run this from the project root."
    exit 1
}

$report = [System.Collections.Generic.List[string]]::new()

[void]$report.Add("RELAY UI INSPECTION")
[void]$report.Add("Project root: $ProjectRoot")
[void]$report.Add("Generated: $(Get-Date)")
[void]$report.Add("")

foreach ($commonMain in $commonMainDirs) {

    [void]$report.Add("=" * 70)
    [void]$report.Add("COMMON MAIN: $($commonMain.FullName)")
    [void]$report.Add("=" * 70)

    # Directory and file structure
    $items = @(
        Get-ChildItem -LiteralPath $commonMain.FullName -Recurse -Force |
        Where-Object {
            $relative = $_.FullName.Substring($commonMain.FullName.Length)
            $segments = $relative -split '[\\/]'
            -not ($segments | Where-Object { $_ -in $ExcludedDirectories })
        }
    )

    [void]$report.Add("")
    [void]$report.Add("--- DIRECTORY STRUCTURE ---")

    foreach ($item in $items) {
        $relative = $item.FullName.Substring($commonMain.FullName.Length).TrimStart('\', '/')
        $prefix = if ($item.PSIsContainer) { "[DIR]  " } else { "[FILE] " }
        [void]$report.Add("$prefix$relative")
    }

    # Kotlin source files
    $kotlinFiles = @(
        Get-ChildItem -LiteralPath $commonMain.FullName -Recurse -File -Filter "*.kt" |
        Where-Object {
            $relative = $_.FullName.Substring($commonMain.FullName.Length)
            $segments = $relative -split '[\\/]'
            -not ($segments | Where-Object { $_ -in $ExcludedDirectories })
        }
    )

    foreach ($file in $kotlinFiles) {
        [void]$report.Add("")
        [void]$report.Add("=" * 70)
        [void]$report.Add("KOTLIN FILE: $($file.FullName)")
        [void]$report.Add("=" * 70)
        [void]$report.Add((Get-Content -LiteralPath $file.FullName -Raw))
    }

    # Module Gradle file
    $moduleRoot = Split-Path (Split-Path $commonMain.FullName -Parent) -Parent

    foreach ($gradleName in @("build.gradle.kts", "build.gradle")) {
        $gradlePath = Join-Path $moduleRoot $gradleName

        if (Test-Path $gradlePath) {
            [void]$report.Add("")
            [void]$report.Add("=" * 70)
            [void]$report.Add("MODULE BUILD FILE: $gradlePath")
            [void]$report.Add("=" * 70)
            [void]$report.Add((Get-Content -LiteralPath $gradlePath -Raw))
            break
        }
    }
}

# Version catalog
$versionCatalog = Join-Path $ProjectRoot "gradle/libs.versions.toml"

if (Test-Path $versionCatalog) {
    [void]$report.Add("")
    [void]$report.Add("=" * 70)
    [void]$report.Add("VERSION CATALOG: $versionCatalog")
    [void]$report.Add("=" * 70)
    [void]$report.Add((Get-Content -LiteralPath $versionCatalog -Raw))
}

# Write report
$outputDirectory = Split-Path $OutputPath -Parent

if ($outputDirectory -and !(Test-Path $outputDirectory)) {
    New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
}

[System.IO.File]::WriteAllText(
    $OutputPath,
    ($report -join [Environment]::NewLine),
    [System.Text.UTF8Encoding]::new($true)
)

Write-Host ""
Write-Host "Inspection complete!" -ForegroundColor Green
Write-Host "Found $($commonMainDirs.Count) commonMain director(y/ies)."
Write-Host "Report: $OutputPath" -ForegroundColor Cyan
