#!/usr/bin/env bash

javac -cp src/main/java -d build/ src/main/java/com/ton618/tachyon/state/OrderPool.java
javac -cp src/main/java -d build/ src/main/java/com/ton618/tachyon/state/PriceRegistry.java
javac -cp build/ -d build/ src/test/java/com/ton618/tachyon/TestOrderPool.java

