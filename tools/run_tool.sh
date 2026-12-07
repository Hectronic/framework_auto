#!/usr/bin/env bash
# framework_auto - E2E Web Test Automation Framework
# Copyright (C) 2026 Hector Alvarez
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.
#
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail

BASEDIR="$(cd "$(dirname "$0")" && pwd)"
VENV_DIR="$BASEDIR/.venv"
REQ_FILE="$BASEDIR/requirements.txt"
STAMP_FILE="$VENV_DIR/.requirements.sha256"
PYTHON_CMD="$VENV_DIR/bin/python"
PIP_CMD="$VENV_DIR/bin/pip"

create_venv() {
    echo "[tools] Creating virtual environment in $VENV_DIR..."
    rm -rf "$VENV_DIR"

    if ! python3 -m venv "$VENV_DIR"; then
        python3 -m venv "$VENV_DIR" --without-pip
    fi

    if [ ! -f "$PIP_CMD" ]; then
        "$PYTHON_CMD" -m ensurepip --upgrade || true
    fi

    if [ ! -f "$PIP_CMD" ]; then
        echo "[tools] Error: pip could not be bootstrapped in $VENV_DIR" >&2
        exit 1
    fi
}

if [ ! -d "$VENV_DIR" ] || [ ! -f "$PIP_CMD" ]; then
    create_venv
fi

REQ_HASH="$(sha256sum "$REQ_FILE" | awk '{print $1}')"
if [ ! -f "$STAMP_FILE" ] || [ "$(cat "$STAMP_FILE")" != "$REQ_HASH" ]; then
    echo "[tools] Installing Python dependencies..."
    "$PIP_CMD" install --quiet -r "$REQ_FILE"
    echo "$REQ_HASH" > "$STAMP_FILE"
fi

SCRIPT="$1"
shift

if [ ! -f "$SCRIPT" ]; then
    if [ -f "$BASEDIR/../$SCRIPT" ]; then
        SCRIPT="$BASEDIR/../$SCRIPT"
    elif [ -f "$BASEDIR/$SCRIPT" ]; then
        SCRIPT="$BASEDIR/$SCRIPT"
    else
        echo "[tools] Error: Script '$SCRIPT' not found." >&2
        exit 1
    fi
fi

exec "$PYTHON_CMD" "$SCRIPT" "$@"
