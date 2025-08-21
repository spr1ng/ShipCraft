@echo off
REM Run ShipCraft with JVM arguments to allow reflection access for Groovy
REM This fixes the InaccessibleObjectException on Java 9+

REM Build the project first (uncomment if you need to rebuild)
REM ant jar

REM Run with JVM arguments to allow reflection access
java --add-opens java.base/java.lang=ALL-UNNAMED ^
     --add-opens java.base/java.lang.reflect=ALL-UNNAMED ^
     --add-opens java.base/java.util=ALL-UNNAMED ^
     --add-opens java.base/java.io=ALL-UNNAMED ^
     -cp "dist\ShipCraft.jar;lib\core.jar;lib\groovy-all-1.7.6.jar;lib\groovy-engine.jar;lib\jruby-engine.jar;lib\jruby.jar;lib\JTattoo.jar;lib\bsh-2.0b5.jar;lib\luaj-jse-3.0.1.jar;lib\jython-standalone-2.7.3.jar;lib\nashorn-core-15.4.jar;lib\asm-9.4.jar;lib\asm-commons-9.4.jar;lib\asm-tree-9.4.jar;lib\asm-util-9.4.jar" ^
     shipcraft.core.GameManager

pause
