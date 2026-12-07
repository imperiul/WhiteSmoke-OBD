@echo off
chcp 65001 >nul
rem Enkratno: ustvari podpisni kljuc za izdajo (GR-PWA-05). Geslo vpises SAM; kljuc in geslo NISTA v gitu.
rem Naredi varnostno kopijo mape podpis\ (npr. na USB) - brez kljuca posodobitev aplikacije ni mogoca.
cd /d "%~dp0.."
if exist podpis\whitesmoke-izdaja.jks (
  echo Kljuc ze obstaja: podpis\whitesmoke-izdaja.jks
  goto konec
)
if not exist podpis mkdir podpis
keytool -genkeypair -v -keystore podpis\whitesmoke-izdaja.jks -alias whitesmoke -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=WhiteSmoke OBD"
if errorlevel 1 goto konec
set /p GESLO=Ponovno vpisi geslo kljuca (zapise se v podpis\keystore.properties): 
(
  echo storeFile=podpis/whitesmoke-izdaja.jks
  echo storePassword=%GESLO%
  echo keyAlias=whitesmoke
  echo keyPassword=%GESLO%
) > podpis\keystore.properties
echo Kljuc ustvarjen. Sedaj lahko pozenes orodja\zgradi-izdajo.bat
:konec
pause
