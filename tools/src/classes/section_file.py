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

"""Reusable page section YAML persistence model."""

import os

import yaml

from src.classes.page_element import PageElement


class SectionFile:
    """Stores a reusable page section (such as a navbar or footer) and its child elements."""

    def __init__(self, section_name, base_dir="sections"):
        self.elements = []
        self.base_dir = base_dir
        self.section_name = section_name
        self.root_element = None
        self.file_path = os.path.join(self.base_dir, f"{self.section_name}_section.yaml")

    def set_root_element(self, element):
        """Set the root container PageElement for this section."""
        self.root_element = (
            element if isinstance(element, PageElement) else PageElement.from_dict(element)
        )

    def load(self):
        """Load section data from YAML if the file exists."""
        if os.path.exists(self.file_path):
            with open(self.file_path, "r", encoding="utf-8") as file:
                data = yaml.safe_load(file) or {}
                root_data = data.get("root_element")
                self.root_element = PageElement.from_dict(root_data) if root_data else None
                for elem_dict in data.get("elements") or []:
                    self.elements.append(PageElement.from_dict(elem_dict))

    def to_dict(self):
        """Convert this section into a serializable dictionary."""
        return {
            "root_element": self.root_element.to_dict() if self.root_element else None,
            "elements": [element.to_dict() for element in self.elements],
        }

    def save(self):
        """Persist the section representation to YAML."""
        self.create_definitions_dir()
        with open(self.file_path, "w", encoding="utf-8") as file:
            yaml.dump(self.to_dict(), file, allow_unicode=True)

    def create_definitions_dir(self):
        """Ensure the target directory for section files exists."""
        os.makedirs(self.base_dir, exist_ok=True)

    def add_element(self, element):
        """Add a PageElement or element dictionary to this section."""
        if isinstance(element, PageElement):
            self.elements.append(element)
        elif isinstance(element, dict):
            self.elements.append(PageElement.from_dict(element))

    def remove_element(self, element_key):
        """Remove all section elements matching element_key."""
        self.elements = [element for element in self.elements if element.key != element_key]

    def get_element(self, element_key):
        """Return the first element matching element_key, or None if absent."""
        for element in self.elements:
            if element.key == element_key:
                return element
        return None

    def update_element(self, element_key, new_element):
        """Replace the first element matching element_key with new_element."""
        for i, element in enumerate(self.elements):
            if element.key == element_key:
                self.elements[i] = (
                    new_element
                    if isinstance(new_element, PageElement)
                    else PageElement.from_dict(new_element)
                )
                break
