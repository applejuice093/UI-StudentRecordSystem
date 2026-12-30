# Build without NetBeans. Requires a JDK (17+) on PATH.
# The MySQL Connector/J jar is only needed at runtime: make run MYSQL_JAR=path/to/mysql-connector-j.jar

SRC_DIR   := src
TEST_DIR  := test
OUT_DIR   := out
MAIN      := studentmanagementsystem.StudentManagementSystem
MYSQL_JAR ?= lib/mysql-connector-j.jar
# Compile for Java 17 even on a newer JDK, so the jar runs on any 17+ JVM.
JAVAC     ?= javac
JFLAGS    ?= --release 17 -encoding UTF-8

SOURCES      := $(shell find $(SRC_DIR) -name '*.java')
TEST_SOURCES := $(shell find $(TEST_DIR) -name '*.java')
# Every test/**/*Test.java is run, so new test classes need no Makefile edit.
TEST_CLASSES := $(subst /,.,$(patsubst $(TEST_DIR)/%.java,%,$(filter %Test.java,$(TEST_SOURCES))))

.PHONY: all build test run jar clean help

all: build

build:
	rm -rf $(OUT_DIR)/classes
	mkdir -p $(OUT_DIR)/classes
	$(JAVAC) $(JFLAGS) -d $(OUT_DIR)/classes $(SOURCES)

test: build
	# Start clean so classes of deleted or renamed tests are not left behind.
	rm -rf $(OUT_DIR)/test-classes
	mkdir -p $(OUT_DIR)/test-classes
	$(JAVAC) $(JFLAGS) -cp $(OUT_DIR)/classes -d $(OUT_DIR)/test-classes $(TEST_SOURCES)
	set -e; for t in $(TEST_CLASSES); do java -cp $(OUT_DIR)/classes:$(OUT_DIR)/test-classes $$t; done

run: build
	@test -f "$(MYSQL_JAR)" || { echo "MySQL Connector/J not found: $(MYSQL_JAR). See lib/README.md or pass MYSQL_JAR=path/to/jar." >&2; exit 1; }
	java -cp $(OUT_DIR)/classes:$(MYSQL_JAR) $(MAIN)

# Runnable jar: out/StudentRecordSystem.jar. Connector/J is not bundled; the
# manifest points at lib/mysql-connector-j.jar next to the jar's folder, so
# `java -jar out/StudentRecordSystem.jar` works once that file is in place.
jar: build
	printf 'Main-Class: $(MAIN)\nClass-Path: $(if $(filter /%,$(MYSQL_JAR)),$(MYSQL_JAR),../$(MYSQL_JAR))\n' > $(OUT_DIR)/MANIFEST.MF
	jar cfm $(OUT_DIR)/StudentRecordSystem.jar $(OUT_DIR)/MANIFEST.MF -C $(OUT_DIR)/classes .

clean:
	rm -rf $(OUT_DIR)

help:
	@echo "make build  - compile src/ into out/classes"
	@echo "make test   - compile and run every *Test class under test/ (no DB needed)"
	@echo "make run    - start the GUI (needs MySQL and $(MYSQL_JAR))"
	@echo "make jar    - build out/StudentRecordSystem.jar"
	@echo "make clean  - delete out/"
