# Compila la Parte 2 y la despliega en Tomcat (Windows).
#
#   powershell -ExecutionPolicy Bypass -File herramientas\desplegar-tomcat.ps1            compila, copia el WAR y arranca
#   powershell -ExecutionPolicy Bypass -File herramientas\desplegar-tomcat.ps1 -Parar     detiene Tomcat
#   powershell -ExecutionPolicy Bypass -File herramientas\desplegar-tomcat.ps1 -Reiniciar  además borra la base y la crea de nuevo
#   powershell -ExecutionPolicy Bypass -File herramientas\desplegar-tomcat.ps1 -Desarrollo  además permite entrar sin contraseña (entrar-como.jsp)
#
# También se puede hacer desde NetBeans: abrir la carpeta proyecto\ y pulsar Run.
# Las rutas por defecto son las de este equipo; en otro, pásalas con -Tomcat, -Java y -Maven.

param(
  [string]$Tomcat = 'C:\Users\nolog\tomcat\apache-tomcat-10.1.61',
  [string]$Java = 'C:\Program Files\Java\jdk-23',
  [string]$Maven = '',
  [switch]$Parar,
  [switch]$Reiniciar,
  [switch]$Desarrollo
)

$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = $Java
$env:CATALINA_HOME = $Tomcat   # sin esto, startup.bat solo funciona lanzado desde su carpeta bin

function EstaEnMarcha { [bool](Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) }

if ($Parar) {
  & "$Tomcat\bin\shutdown.bat"
  return
}

# 1. Maven: el que esté instalado o, si no hay, el que trae NetBeans.
if ($Maven -eq '') {
  $instalado = Get-Command mvn.cmd -ErrorAction SilentlyContinue
  if ($instalado) {
    $Maven = $instalado.Source
  } else {
    $Maven = Get-ChildItem 'C:\Program Files\*NetBeans*\netbeans\java\maven\bin\mvn.cmd' -ErrorAction SilentlyContinue |
      Select-Object -Last 1 -ExpandProperty FullName
  }
}
if (-not $Maven) { throw 'No encuentro Maven. Pasa su ruta con -Maven o despliega desde NetBeans.' }

# 2. Compila, pasa las pruebas y genera target\oleum.war.
$pom = Join-Path (Split-Path $PSScriptRoot -Parent) 'proyecto\pom.xml'
& $Maven -f $pom clean package
if ($LASTEXITCODE -ne 0) { throw 'La compilación o las pruebas han fallado: no se despliega.' }

# 3. Base de datos nueva: hay que parar Tomcat, porque Derby la tiene abierta.
if ($Reiniciar) {
  if (EstaEnMarcha) {
    & "$Tomcat\bin\shutdown.bat"
    Start-Sleep -Seconds 6
  }
  Remove-Item "$Tomcat\oleum_bd" -Recurse -Force -ErrorAction SilentlyContinue
}

# 4. Tomcat detecta el WAR nuevo y lo despliega solo (autoDeploy).
Copy-Item (Join-Path (Split-Path $pom) 'target\oleum.war') "$Tomcat\webapps\oleum.war" -Force
if (-not (EstaEnMarcha)) {
  & "$Tomcat\bin\startup.bat"
  Write-Host 'Arrancando Tomcat...'
}
Start-Sleep -Seconds 12
if ($Desarrollo) {
  # Solo en este equipo: no va dentro del WAR y desaparece al volver a desplegar.
  Copy-Item (Join-Path $PSScriptRoot 'entrar-como.jsp') "$Tomcat\webapps\oleum\" -Force
  Start-Process 'http://localhost:8080/oleum/entrar-como.jsp?rol=admin'
} else {
  Start-Process 'http://localhost:8080/oleum/'
}
