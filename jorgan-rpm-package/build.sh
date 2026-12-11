#!/bin/bash

set -e
echo 'Note: requires rpmdevtools ant java-25-openjdk-devel alsa-lib-devel fluidsynth fluidsynth-devel'
fedpkg --release f41 local 
