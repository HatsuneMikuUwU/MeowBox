.PHONY: help doctor core core-sync core-init core-test core-build hevtun assets debug release preview all clean

help:
	@bash ./run help

doctor:
	@bash ./run doctor

core:
	@bash ./run core

core-sync:
	@bash ./run core sync

core-init:
	@bash ./run core init

core-test:
	@bash ./run core test

core-build:
	@bash ./run core build

hevtun:
	@bash ./run hevtun

assets:
	@bash ./run assets

debug:
	@bash ./run apk debug

release:
	@bash ./run apk release

preview:
	@bash ./run apk preview

all:
	@bash ./run all

clean:
	@bash ./run clean
