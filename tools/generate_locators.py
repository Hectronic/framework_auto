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

"""Generate or update locators.properties from analyzed page, section, and form YAMLs."""

import argparse
import os
import sys
from pathlib import Path

TOOLS_ROOT = Path(__file__).resolve().parent
if str(TOOLS_ROOT) not in sys.path:
    sys.path.insert(0, str(TOOLS_ROOT))

from src.classes.form_file import FormFile
from src.classes.page_file import PageFile
from src.classes.section_file import SectionFile
from src.paths import FORMS_DIR, LOCATORS_FILE, PAGES_DIR, SECTIONS_DIR


def load_existing_locators(filepath=LOCATORS_FILE):
    """Load existing key=value locator entries, creating the file if absent."""
    filepath = Path(filepath)
    locators = {}
    if not filepath.exists():
        filepath.parent.mkdir(parents=True, exist_ok=True)
        filepath.touch()
    else:
        with filepath.open("r", encoding="utf-8") as f:
            for line in f:
                if "=" in line and not line.lstrip().startswith("#"):
                    key, value = line.split("=", 1)
                    locators[key.strip()] = value.strip()
    return locators


def _register_elements(locators, elements):
    for element in elements:
        normalized_key = element.get_normalized_key() if element.key else None
        if normalized_key and normalized_key not in locators:
            xpath = element.generate_xpath()
            if xpath:
                locators[normalized_key] = xpath


def process_page_files(locators, pages_dir=PAGES_DIR):
    """Extract missing locators from all flat page YAML files."""
    pages_dir = Path(pages_dir)
    if not pages_dir.is_dir():
        print(f"Pages directory '{pages_dir}' not found; skipping pages.")
        return

    for page_file_name in sorted(os.listdir(pages_dir)):
        if not page_file_name.endswith(".yaml") or page_file_name.endswith("_hierarchical.yaml"):
            continue
        page_file = PageFile(page_file_name[:-5], directory=str(pages_dir))
        page_file.load()
        _register_elements(locators, page_file.elements)


def process_section_files(locators, sections_dir=SECTIONS_DIR):
    """Extract missing locators from all section YAML files."""
    sections_dir = Path(sections_dir)
    if not sections_dir.is_dir():
        print(f"Sections directory '{sections_dir}' not found; skipping sections.")
        return

    for section_file_name in sorted(os.listdir(sections_dir)):
        if not section_file_name.endswith("_section.yaml"):
            continue
        section_name = section_file_name[: -len("_section.yaml")]
        section_file = SectionFile(section_name, base_dir=str(sections_dir))
        section_file.load()
        _register_elements(locators, section_file.elements)


def process_form_files(locators, forms_dir=FORMS_DIR):
    """Extract missing locators from all form YAML files."""
    forms_dir = Path(forms_dir)
    if not forms_dir.is_dir():
        print(f"Forms directory '{forms_dir}' not found; skipping forms.")
        return

    for form_file_name in sorted(os.listdir(forms_dir)):
        if not form_file_name.endswith("_form.yaml"):
            continue
        form_name = form_file_name[: -len("_form.yaml")]
        form_file = FormFile(form_name, base_dir=str(forms_dir))
        form_file.load()
        _register_elements(locators, form_file.elements)


def main(
    pages_dir=PAGES_DIR,
    sections_dir=SECTIONS_DIR,
    locators_file=LOCATORS_FILE,
    forms_dir=FORMS_DIR,
):
    locators_file = Path(locators_file)
    locators = load_existing_locators(locators_file)

    process_page_files(locators, pages_dir)
    process_section_files(locators, sections_dir)
    process_form_files(locators, forms_dir)

    locators_file.parent.mkdir(parents=True, exist_ok=True)
    with locators_file.open("w", encoding="utf-8") as f:
        for key, value in locators.items():
            f.write(f"{key} = {value}\n")

    print(f"Updated '{locators_file}' with {len(locators)} locator(s).")


def build_parser():
    parser = argparse.ArgumentParser(
        description="Generate/update locators.properties from analyzed YAML files."
    )
    parser.add_argument("--pages-dir", default=str(PAGES_DIR), help="Directory containing page YAMLs")
    parser.add_argument("--sections-dir", default=str(SECTIONS_DIR), help="Directory containing section YAMLs")
    parser.add_argument("--forms-dir", default=str(FORMS_DIR), help="Directory containing form YAMLs")
    parser.add_argument("--locators-file", default=str(LOCATORS_FILE), help="Output locators.properties file")
    return parser


if __name__ == "__main__":
    cli_args = build_parser().parse_args()
    main(cli_args.pages_dir, cli_args.sections_dir, cli_args.locators_file, cli_args.forms_dir)
