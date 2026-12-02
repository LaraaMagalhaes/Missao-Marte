# Compila a versão original (Fase 0) com javac. As classes estão no pacote padrão.
# Uso: .\build.ps1        (compila)
#      .\build.ps1 -Run   (compila e executa)
param([switch]$Run)

$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if (Test-Path out) {
        Remove-Item -Recurse -Force out
    }

    $fontes = Get-ChildItem -Path src -Filter *.java | ForEach-Object { $_.FullName }
    javac --release 17 -encoding UTF-8 -d out $fontes
    if ($LASTEXITCODE -ne 0) {
        throw "Falha na compilacao (javac terminou com codigo $LASTEXITCODE)."
    }
    Write-Host "Compilado em out\"

    if ($Run) {
        java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out Main
    }
}
finally {
    Pop-Location
}
