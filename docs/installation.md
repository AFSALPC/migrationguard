# Installation

Version 0.1.0 ships as source code without prebuilt binaries.

1. Install a [JDK 21](https://adoptium.net/temurin/releases/?version=21) for your platform. Select it in the shell used for the Maven Wrapper and the CLI.
2. Install [Docker Desktop](https://docs.docker.com/desktop/) on Windows or macOS, or [Docker Engine](https://docs.docker.com/engine/install/) on Linux. Use Linux containers and start the daemon.
3. Install [Git](https://git-scm.com/downloads) if you need to clone the repository. Run commands from its root.

## Get the source

```sh
git clone https://github.com/AFSALPC/migrationguard.git
cd migrationguard
git checkout v0.1.0
```

If using a GitHub source archive, extract it and enter the extracted directory instead of running the Git commands. If the executable bit was lost, run `chmod +x mvnw bin/migrationguard` on Unix.

Follow the build instructions for [PowerShell](#powershell) or [Linux and macOS](#linux-and-macos) before trying the optional launchers.

## Optional command launchers

After packaging, run `.\bin\migrationguard.cmd --version` in PowerShell or `./bin/migrationguard --version` on Unix. The scripts locate the JAR relative to the checkout and keep your shell's working directory for migration and report paths. They prefer `JAVA_HOME` and fall back to `java` on `PATH`.

To use `migrationguard` from other directories, add the checkout's `bin` directory to your current session after building.

```powershell
$env:Path = "$((Resolve-Path .\bin).Path);$env:Path"
migrationguard --help
```

```sh
export PATH="$PWD/bin:$PATH"
migrationguard --help
```

## PowerShell

When multiple JDKs are installed, set `JAVA_HOME` to the actual JDK root for this session.

```powershell
$env:JAVA_HOME = Read-Host 'JDK 21 installation directory'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd -version
docker version
.\mvnw.cmd clean package
java -jar target/migrationguard.jar --version
```

## Linux and macOS

Select Java 21 with your JDK manager. On macOS you can use `export JAVA_HOME="$(/usr/libexec/java_home -v 21)"` followed by `export PATH="$JAVA_HOME/bin:$PATH"`.

```sh
java -version
./mvnw -version
docker version
./mvnw clean package
java -jar target/migrationguard.jar --version
```

The [Maven Wrapper](https://maven.apache.org/wrapper/) pins Maven 3.9.16 and verifies its distribution checksum. First use requires access to Maven Central and Docker image registries. Keep the complete shaded `target/migrationguard.jar`. The `original-` JAR lacks dependencies.

With the JAR built, Java 21 and a working Docker environment suffice to validate migrations. Docker is unnecessary for help, version, unit tests and packaging. Continue to [getting started](getting-started.md).
