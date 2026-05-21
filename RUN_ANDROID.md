# Android Run

Use PowerShell in this project directory:

```powershell
.\run-android.ps1
```

If no emulator is running, start the prepared AVD first:

```powershell
.\run-android.ps1 -StartEmulator
```

Useful options:

```powershell
.\run-android.ps1 -SkipBuild
.\run-android.ps1 -StartEmulator -AvdName Sudoku_API_34
```
