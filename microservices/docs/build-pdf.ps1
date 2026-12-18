# Rebuilds ..\Microservices-Step-by-Step-Guide.pdf from guide.html using Microsoft Edge.
$edge = "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe"
$pdf = Join-Path (Split-Path $PSScriptRoot) 'Microservices-Step-by-Step-Guide.pdf'
$html = ([Uri](Join-Path $PSScriptRoot 'guide.html')).AbsoluteUri
$profileDir = Join-Path $env:TEMP 'ems-guide-edge'   # separate profile, so an open Edge window does not interfere
$started = Get-Date
Start-Process $edge -Wait -ArgumentList '--headless', '--disable-gpu', '--no-pdf-header-footer', "--user-data-dir=`"$profileDir`"", "--print-to-pdf=`"$pdf`"", "`"$html`""
if (-not (Test-Path $pdf) -or (Get-Item $pdf).LastWriteTime -lt $started) { throw "PDF was not written. Close it if it is open in a viewer, then retry." }
Write-Output "Wrote $pdf"
