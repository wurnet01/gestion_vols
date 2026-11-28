#!/bin/sh
# Mode démo sans Oracle (données en mémoire)
mkdir -p /tmp/gv-demo && printf 'mode=demo\n' > /tmp/gv-demo/config.properties
cd /tmp/gv-demo && java -cp "$OLDPWD/out" gestionvols.Main
