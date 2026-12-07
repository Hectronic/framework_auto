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

"""Extracted HTML form YAML persistence model."""

import os

import yaml

from src.classes.page_element import PageElement


class FormFile:
    """Stores elements belonging to an analyzed HTML form."""

    def __init__(self, form_name, base_dir="forms"):
        self.form_name = form_name
        self.base_dir = base_dir
        self.elements = []
        self.file_path = os.path.join(self.base_dir, f"{self.form_name}_form.yaml")

    def create_definitions_dir(self):
        """Ensure the target directory for form YAML files exists."""
        os.makedirs(self.base_dir, exist_ok=True)

    def load(self):
        """Load form elements from YAML if the file exists."""
        if os.path.exists(self.file_path):
            with open(self.file_path, "r", encoding="utf-8") as file:
                data = yaml.safe_load(file) or {}
                self.elements = [
                    PageElement.from_dict(elem_dict) for elem_dict in data.get("elements") or []
                ]

    def save(self):
        """Persist form elements to YAML."""
        self.create_definitions_dir()
        elements_data = [
            elem.to_dict() if isinstance(elem, PageElement) else elem for elem in self.elements
        ]
        with open(self.file_path, "w", encoding="utf-8") as file:
            yaml.dump({"elements": elements_data}, file, allow_unicode=True)

    def add_element(self, element):
        """Append a PageElement or element dictionary to the form."""
        if isinstance(element, (PageElement, dict)):
            self.elements.append(element)
        else:
            self.elements.append(PageElement.from_dict(element))

    def remove_element(self, element_key):
        """Remove all elements matching element_key from the form."""
        self.elements = [elem for elem in self.elements if self._get_key(elem) != element_key]

    def get_element(self, element_key):
        """Return the first form element matching element_key, or None."""
        for elem in self.elements:
            if self._get_key(elem) == element_key:
                return elem
        return None

    def update_element(self, element_key, new_element):
        """Replace the first form element matching element_key with new_element."""
        for i, elem in enumerate(self.elements):
            if self._get_key(elem) == element_key:
                if isinstance(new_element, (PageElement, dict)):
                    self.elements[i] = new_element
                else:
                    self.elements[i] = PageElement.from_dict(new_element)
                break

    @staticmethod
    def _get_key(element):
        if isinstance(element, PageElement):
            return element.key
        return element.get("key")
