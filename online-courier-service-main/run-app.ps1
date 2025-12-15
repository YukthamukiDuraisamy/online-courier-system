# Run Application
# Use system Maven installation
$mvnCmd = "D:\java-dep\maven\apache-maven-3.9.11-bin\apache-maven-3.9.11\bin\mvn.cmd"

# Fallback to local Maven if system Maven doesn't exist
if (-not (Test-Path $mvnCmd)) {
    $mvnCmd = Join-Path $PSScriptRoot '.maven\apache-maven-3.9.9\bin\mvn.cmd'
}

Write-Host "Starting Courier Service Application..."
Write-Host "Using Maven: $mvnCmd"
& $mvnCmd spring-boot:run

