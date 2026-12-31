#!/bin/sh
# Needs a JDK 21+. The stubs only provide the names used from Minecraft and Fabric; they are not packed into the jar.
set -e
cd "$(dirname "$0")"; rm -rf out; mkdir -p out/stubs out/classes
javac --release 21 -d out/stubs $(find stubs -name '*.java')
javac --release 21 -g:none -Xlint:all -cp out/stubs -d out/classes $(find src -name '*.java')
cp -r res/* out/classes/
cp LICENSE out/classes/LICENSE_fpstext
jar cf fps-text-hud-mc26.3.jar -C out/classes .
