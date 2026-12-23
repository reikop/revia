# 내비 패치: keep only the parts of dexlib2 / guava that io.reikop.revia.navipatch reaches (scripts/build.py, dashboard).
-keep class io.reikop.revia.navipatch.** { *; }
-dontobfuscate
-dontoptimize
-ignorewarnings
