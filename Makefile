SRC_DIR = src
BIN_DIR = bin

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

.PHONY: all compile run dijkstra bellman clean

all: compile

compile:
	@mkdir -p $(BIN_DIR)
	javac -d $(BIN_DIR) $(SOURCES)

run: compile
	java -cp $(BIN_DIR) Benchmark

dijkstra: compile
	java -cp $(BIN_DIR) algoritmos.Dijkstra

bellman: compile
	java -cp $(BIN_DIR) algoritmos.BellmanFord

clean:
	rm -rf $(BIN_DIR)