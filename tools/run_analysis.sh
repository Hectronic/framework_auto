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
rm -rf "$BASEDIR/workspace/pages" "$BASEDIR/workspace/sections"
mkdir -p "$BASEDIR/workspace/pages" "$BASEDIR/workspace/sections"

shopt -s nullglob
definitions=("$BASEDIR"/definitions/*_definition.yaml)
if [ ${#definitions[@]} -eq 0 ]; then
    echo "No definition files found in $BASEDIR/definitions."
    exit 0
fi

for definition in "${definitions[@]}"; do
    filename="$(basename -- "$definition")"
    page_name="${filename%_definition.yaml}"
    echo "Analyzing page '$page_name'..."
    bash "$BASEDIR/run_tool.sh" "$BASEDIR/analyzer.py" "$page_name"
done
