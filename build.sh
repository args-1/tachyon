#!/usr/bin/env bash

javac -cp src/main/java -d build/ src/main/java/com/ton618/redshift/state/OrderPool.java
javac -cp build/ -d build/ src/main/java/com/ton618/redshift/state/TestOrderPool.java

