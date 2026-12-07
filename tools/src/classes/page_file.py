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

"""Analyzed page YAML persistence model."""

import logging
import os

import yaml

from src.classes.page_element import PageElement


class PageFile:
    """Stores flat and hierarchical element snapshots, sections, and forms for a web page."""

    def __init__(self, page_name, url=None, directory="pages"):
        self.page_name = page_name
        self.url = url
        self.directory = directory
        self.file_path = f"{self.directory}/{self.page_name}.yaml"
        self.file_path_hierarchical = f"{self.directory}/{self.page_name}_hierarchical.yaml"
        self.elements = []
        self.elements_hierarchical = []
        self.sections = []
        self.forms = []

    def load(self):
        """Load page data from YAML if the file exists."""
        if os.path.exists(self.file_path):
            with open(self.file_path, "r") as file:
                data = yaml.safe_load(file) or {}
                self.url = data.get("url")
                elements_data = data.get("elements") or []
                if isinstance(elements_data, dict):
                    for elem_dict in elements_data.values():
                        self.elements.append(PageElement.from_dict(elem_dict))
                elif isinstance(elements_data, list):
                    for elem_dict in elements_data:
                        self.elements.append(PageElement.from_dict(elem_dict))

                self.sections = data.get("sections") or []
                self.forms = data.get("forms") or []
        else:
            logging.getLogger(__name__).info(
                "Page file %s not found; a new file will be created.", self.file_path
            )

    def save(self):
        """Save the flat page representation to YAML."""
        data = {
            "page_name": self.page_name,
            "url": self.url,
            "elements": self.elements,
            "sections": self.sections,
            "forms": self.forms,
        }
        if not os.path.exists(self.directory):
            os.makedirs(self.directory)

        with open(self.file_path, "w") as file:
            yaml.dump(data, file, default_flow_style=False, allow_unicode=True)

    def save_hierarchical(self):
        """Save the hierarchical page representation to YAML."""
        data = {
            "page_name": self.page_name,
            "url": self.url,
            "elements": self.elements_hierarchical,
            "sections": self.sections,
            "forms": self.forms,
        }
        if not os.path.exists(self.directory):
            os.makedirs(self.directory)

        with open(self.file_path_hierarchical, "w") as file:
            yaml.dump(data, file, default_flow_style=False, allow_unicode=True)

    def add_element(self, element):
        """Append a PageElement (as dict) or raw element dict to this page."""
        if isinstance(element, PageElement):
            self.elements.append(element.to_dict())
        elif isinstance(element, dict):
            self.elements.append(element)

    def remove_element(self, element_key):
        """Remove elements matching element_key from this page."""
        self.elements = [e for e in self.elements if e.get("key") != element_key]

    def add_section(self, section_name):
        """Associate a reusable section name with this page."""
        if section_name not in self.sections:
            self.sections.append(section_name)

    def remove_section(self, section_name):
        """Disassociate a section name from this page."""
        if section_name in self.sections:
            self.sections.remove(section_name)

    def add_form(self, form_name):
        """Associate an extracted form identifier with this page."""
        if form_name not in self.forms:
            self.forms.append(form_name)

    def remove_form(self, form_name):
        """Remove a form identifier from this page."""
        if form_name in self.forms:
            self.forms.remove(form_name)
