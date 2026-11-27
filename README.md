# Orbital Cannon Helper (Minecraft 26.2, Fabric, client-side)

Build (needs JDK 25):

    Windows:  gradlew.bat build
    Mac/Linux: ./gradlew build

The jar appears in `build/libs/orbital-cannon-helper-1.0.0.jar`
(ignore any `-sources` jar). Drop it in `.minecraft/mods` together with
Fabric Loader 0.20.1+ and Fabric API 0.161.0+26.2. Client-side only.

No local Java? Push this folder to a GitHub repo; the Actions workflow
in `.github/workflows/build.yml` builds the jar and attaches it as an artifact.

Commands: /set origin <x> <z> (also /set orgin), /fishing rod <ticks>,
/betwen <ticks>, /tick <ticks>, /switch, /test.
Trigger: reel in a fishing rod named "stab".
