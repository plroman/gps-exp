.PHONY: all compile run clean

all: compile run

compile:
	./bin/compile.sh

run:
	./bin/run.sh debug.cfg

clean:
	find . -name '*.class' -delete
