$ErrorActionPreference = 'Stop'

function Invoke-Verification {
  param(
    [Parameter(Mandatory = $true)][string]$Directory,
    [Parameter(Mandatory = $true)][string]$Executable,
    [Parameter(Mandatory = $true)][string[]]$Arguments
  )

  Push-Location (Join-Path $PSScriptRoot $Directory)
  try {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) {
      throw "Falló '$Executable $($Arguments -join ' ')'. Código: $LASTEXITCODE"
    }
  }
  finally {
    Pop-Location
  }
}

Invoke-Verification -Directory 'backend' -Executable '.\mvnw.cmd' -Arguments @('verify')
Invoke-Verification -Directory 'frontend' -Executable 'npx' -Arguments @('ng', 'test', '--watch=false')
Invoke-Verification -Directory 'frontend' -Executable 'npm' -Arguments @('run', 'test:a11y')

Write-Host 'Verificación completa: backend, pruebas unitarias del frontend y axe/Playwright.'
