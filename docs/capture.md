# Demonstration provenance

The PNGs were captured from the actual Swing window on Linux with a virtual X display. `demo.gif` sequences those unmodified UI captures with stage captions. The SVG is a conceptual process diagram, not runtime telemetry. The inputs are synthetic; generated example passwords are public and must never be reused.

To reproduce, build first, then run `DemoCapture` from a clean directory containing the relevant fixture (`sample.raw` or `sample.docx`) copied from `fixtures/`. Pass the project name and an absolute destination directory. For example on Linux:

```sh
java -cp /absolute/project/build/classes:/absolute/project/build/test DemoCapture password-generation /tmp/captures
```

A graphical display is required. The capture harness exercises actual Swing button handlers; it exits the JVM when complete. For metadata, `edited.docx` must not already exist.
