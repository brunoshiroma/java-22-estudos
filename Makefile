JEP454:
# o --enable-native-access=ALL-UNNAMED é necessario pois sem ele dá o warning "java.lang.foreign.Linker::downcallHandle has been called by FFM in an unnamed module",
	java --enable-native-access=ALL-UNNAMED JEP454.java