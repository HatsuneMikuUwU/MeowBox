.PHONY: help doctor core core-sync core-init core-test core-build hevtun assets debug release preview all clean

help:
	@./run help

doctor:
	@./run doctor

core:
	@./run core

core-sync:
	@./run core sync

core-init:
	@./run core init

core-test:
	@./run core test

core-build:
	@./run core build

hevtun:
	@./run hevtun

assets:
	@./run assets

debug:
	@./run apk debug

release:
	@./run apk release

preview:
	@./run apk preview

all:
	@./run all

clean:
	@./run clean
