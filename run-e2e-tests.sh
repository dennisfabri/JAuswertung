#!/usr/bin/env bash
# Runs the end-to-end tests in jauswertung-e2e: they start the whole application, open competitions created in code
# and work the time input, the heat input and the electronic timing with keyboard and mouse.
#
#   ./run-e2e-tests.sh                                  all end-to-end tests, on a virtual display (xvfb-run)
#   ./run-e2e-tests.sh -Dtest=ZeiteingabeE2ETest        one test class (or Class#method)
#   ./run-e2e-tests.sh -o                               offline; further arguments go to Maven
#   E2E_DISPLAY=1 ./run-e2e-tests.sh                    on the real display, to watch (do not type meanwhile)
#
# The tests use their own preferences, temporary directory and home directory below jauswertung-e2e/target.
set -euo pipefail
cd "$(dirname "$0")"

runner=()
if [ "${E2E_DISPLAY:-0}" != 1 ]; then
    if ! command -v xvfb-run > /dev/null; then
        echo "xvfb-run is missing; install xvfb or run with E2E_DISPLAY=1" >&2
        exit 1
    fi
    runner=(xvfb-run -a)
fi

exec nice -n 19 "${runner[@]}" mvn -pl jauswertung-e2e -am -De2e \
    -Dtest='de.df.jauswertung.e2e.**' -Dsurefire.failIfNoSpecifiedTests=false "$@" verify
