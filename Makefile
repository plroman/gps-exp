.PHONY: all compile run clean

all: compile run

compile:
	./bin/compile.sh

run:
	./bin/run.sh

clean:
	find . -name '*.class' -delete
