# Uploads all wiki pages at once. Run it AFTER the first wiki page (Home) was created on GitHub.
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$tmp = Join-Path $env:TEMP "custom-scoreboard-wiki"
if (Test-Path $tmp) { Remove-Item -Recurse -Force $tmp }
git clone https://github.com/luciencard/custom-scoreboard.wiki.git $tmp
Copy-Item (Join-Path $here "*.md") $tmp -Force
Set-Location $tmp
git add -A
git commit -m "Update wiki pages"
git push
Write-Host "Wiki updated: https://github.com/luciencard/custom-scoreboard/wiki"
