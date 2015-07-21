# Made to debug easily
.PHONY: all compile run clean

all: compile run

compile:
	./bin/compile.sh

run:
	./bin/debug_run.sh debug.cfg

clean:
	find src/ -name '*.class' -delete
