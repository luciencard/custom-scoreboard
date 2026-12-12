# Uploads every jar in dist/ to Modrinth as a new version of the project.
# Usage (PowerShell, from the repo folder):   .\publish-modrinth.ps1
# It asks for a Modrinth personal access token (https://modrinth.com/settings/pats, scope "Create versions").
# The token is only used in this window and is never saved.
param(
    [string]$Project = "custom-scoreboard-hud",
    [string]$Dist = (Join-Path $PSScriptRoot "dist")
)
$ErrorActionPreference = "Stop"

$token = $env:MODRINTH_TOKEN
if (-not $token) {
    $secure = Read-Host "Modrinth token (Create versions)" -AsSecureString
    $token = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
}
$headers = @{ Authorization = $token; "User-Agent" = "custom-scoreboard-publisher" }
$api = "https://api.modrinth.com/v2"

$proj = Invoke-RestMethod "$api/project/$Project" -Headers $headers
Write-Host "Project: $($proj.title) ($($proj.id))"
$existingVersions = @(Invoke-RestMethod "$api/project/$($proj.id)/version" -Headers $headers)
$existing = @($existingVersions | ForEach-Object { $_.version_number })

# Modrinth sets the environment per version: the mod is needed on the client, optional on the server (server mode)
$environment = "client_only_server_optional"
$envTmp = Join-Path $env:TEMP "modrinth-env.json"
function Set-Environment($versionId) {
    [IO.File]::WriteAllText($envTmp, "{""environment"":""$environment""}", (New-Object Text.UTF8Encoding $false))
    $code = & curl.exe -s -o NUL -w "%{http_code}" -X PATCH "https://api.modrinth.com/v3/version/$versionId" `
        -H "Authorization: $token" -H "User-Agent: custom-scoreboard-publisher" -H "Content-Type: application/json" --data-binary "@$envTmp"
    if ($code -eq "204") { return $true }
    Write-Host "  environment not set for $versionId ($code)" -ForegroundColor Yellow; return $false
}
$fixed = 0
foreach ($v in $existingVersions) { if (Set-Environment $v.id) { $fixed++ } }
Write-Host "Environment set on $fixed existing versions."

# Changelog = the newest section of CHANGELOG.md
$cl = Get-Content (Join-Path $PSScriptRoot "CHANGELOG.md") -Raw -Encoding UTF8
$changelog = ($cl -split "(?m)^## ")[1]
$changelog = "## " + $changelog.Trim()

$jars = Get-ChildItem $Dist -Filter "custom-scoreboard-*.jar" | Sort-Object Name
$tmp = Join-Path $env:TEMP "modrinth-version.json"
$ok = 0; $skip = 0; $fail = 0
foreach ($jar in $jars) {
    if ($jar.Name -notmatch '^custom-scoreboard-(?<ver>[^+]+)\+(?<loader>fabric|neoforge|forge)-(?<mc>.+)\.jar$') { continue }
    $number = "$($Matches.ver)+$($Matches.loader)-$($Matches.mc)"
    if ($existing -contains $number) { Write-Host "skip  $number (already on Modrinth)"; $skip++; continue }
    $loader = $Matches.loader; $mc = $Matches.mc
    # @(...) around the if: PowerShell would turn a one-item array into a plain string
    $loaders = @(if ($loader -eq "fabric") { "fabric", "quilt" } else { $loader })
    $loaderName = @{ fabric = "Fabric/Quilt"; neoforge = "NeoForge"; forge = "Forge" }[$loader]
    $deps = @()
    # Server mode on a Fabric server needs Fabric API (optional for players)
    if ($loader -eq "fabric" -and $mc -eq "26.4") { $deps = @(@{ project_id = "P7dR8mSH"; dependency_type = "optional" }) }
    $data = [ordered]@{
        name = "Custom Scoreboard $($Matches.ver) ($loaderName $mc)"
        version_number = $number
        changelog = $changelog
        dependencies = $deps
        game_versions = @($mc)
        version_type = "release"
        loaders = $loaders
        featured = $false
        project_id = $proj.id
        file_parts = @("file")
        primary_file = "file"
    }
    [IO.File]::WriteAllText($tmp, ($data | ConvertTo-Json -Depth 5), (New-Object Text.UTF8Encoding $false))
    $out = & curl.exe -s -w "`n%{http_code}" -X POST "$api/version" `
        -H "Authorization: $token" -H "User-Agent: custom-scoreboard-publisher" `
        -F "data=<$tmp;type=application/json" -F "file=@$($jar.FullName);type=application/java-archive"
    $code = ($out -split "`n")[-1]
    if ($code -eq "200") {
        Write-Host "ok    $number"; $ok++
        $created = ($out -split "`n")[0] | ConvertFrom-Json
        Set-Environment $created.id | Out-Null
    }
    else { Write-Host "FAIL  $number ($code): $(($out -split "`n")[0])" -ForegroundColor Red; $fail++ }
    Start-Sleep -Milliseconds 400
}
Remove-Item $tmp -ErrorAction SilentlyContinue
Write-Host ""
Write-Host "Done: $ok uploaded, $skip skipped, $fail failed."
