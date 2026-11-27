# Compila a Fase 1 com javac.
# Uso: .\build.ps1        (compila)
#      .\build.ps1 -Run   (compila e executa)
param([switch]$Run)

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if (Test-Path out) {
        Remove-Item -Recurse -Force out
    }

    $fontes = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    javac --release 17 -encoding UTF-8 -d out $fontes
    if ($LASTEXITCODE -ne 0) {
        throw "Falha na compilacao (javac terminou com codigo $LASTEXITCODE)."
    }
    Write-Host "Compilado em out\"

    if ($Run) {
        java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out br.edu.unifor.missaomarte.Main
    }
}
finally {
    Pop-Location
}
