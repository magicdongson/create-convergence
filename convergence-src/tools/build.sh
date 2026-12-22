#!/bin/bash
set -e
P=/home/mathew/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/libraries
CP="$P/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-client.jar:$P/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar:$P/net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar"
CP="$CP:/home/mathew/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/1.21.1(1)/minecraft/mods/create-1.21.1-6.0.10.jar"
CP="$CP:$(find $P -name '*.jar' ! -name '*installer*' ! -path '*/net/minecraft/client/*' ! -path '*/neoforge/21.1.268/*' ! -path '*fancymodloader*/10.*' ! -path '*fancymodloader*/4.0.44*' | tr '\n' ':')"
for m in "$@"; do
  rm -rf $m/classes; mkdir -p $m/classes
  javac --release 21 -nowarn -encoding UTF-8 -cp "$CP" -d $m/classes $(find $m/src -name '*.java')
  cp -r $m/res/. $m/classes/
  (cd $m/classes && jar --create --file ../$m.jar .)
  echo "built $m.jar"
done
