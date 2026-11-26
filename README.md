# Password Generation

A local password generator. Every character is sampled independently from a deduplicated set of Unicode code points.

<img src="docs/media/demo.gif" alt="Actual Password Generation application demonstration" width="960">

<sub>Recorded from the Java desktop application using synthetic inputs. [Capture details](docs/capture.md) · [Still frames](docs/media)</sub>

## Run

Java 21+. Windows: open `run.bat`. Linux/macOS: `sh run.sh`. A source checkout builds with JDK 21 on first launch; the downloadable package includes a compiled JAR.

```sh
sh scripts/build.sh
java -jar dist/app.jar
```

## Processing path

<img src="docs/media/pipeline.svg" alt="Password Generation processing stages" width="960">

## Sampling contract

| Input | Behavior |
|---|---|
| Length | 1–4096 Unicode code points |
| ASCII | 94 printable non-space characters |
| Mixed | ASCII + Greek + Cyrillic + Hebrew + Arabic |
| Random | Select one additional alphabet, then sample uniformly |
| Custom | Extend ASCII; remove duplicates, controls, combining marks |

`SecureRandom.nextInt(pool.length)` chooses each index independently. No class is forcibly inserted; the output distribution is not conditioned on meeting a website's password policy. The entropy display is `L × log₂(N)` conditional on the pool. For 32 ASCII characters, that is approximately 209.7 bits of theoretical entropy.

## Design notes

- `PasswordGeneration.java`: Unicode pool construction and CSPRNG sampling.
- `Desktop.java`: parameter input, display, copy and clear.
- `RegressionTest.java`: 24 length/alphabet combinations and pool-membership checks.

No account, network or password storage by the program. Clipboard history and the terminal can retain disclosed secrets; clearing the view does not securely erase memory. Unicode compatibility depends on the receiving service. Never use the passwords visible in the demo.

## Verification

`sh scripts/build.sh` compiles the engine, desktop and tests, then runs the regression before packaging. The Windows equivalent is `scripts\build.bat`. See [local test output](docs/verification.txt). A GitHub Actions workflow is included for Linux and Windows; those hosted runs have not yet been executed.

```text
src/main/java/    engine + desktop
src/test/java/    regression + capture harness
docs/media/       actual captures + animated process diagram
scripts/          reproducible JDK build
```
