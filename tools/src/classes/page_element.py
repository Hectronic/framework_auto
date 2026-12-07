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

"""HTML element model supporting XPath generation, key normalization, and YAML serialization."""

import re

import yaml


class PageElement:
    """Represents an identifiable HTML element extracted by the page analyzer."""

    def __init__(self, element=None, key=None, value=None, selector=None, type=None, test=True):
        self.key = key
        self.selector = selector
        self.type = type
        self.value = value
        self.test = test
        self.elements = []

        if element is not None:
            self.from_soup_element(element)

    def add_element(self, element):
        """Append a child PageElement to this element's hierarchy."""
        if element:
            self.elements.append(element)

    def from_soup_element(self, soup_element):
        """Populate element metadata from a BeautifulSoup tag."""
        self.key, self.selector = self.get_element_name(soup_element)
        self.type = soup_element.name
        self.value = self.get_element_value(soup_element)
        if soup_element.name == "a":
            if soup_element.has_attr("target") and soup_element["target"] == "_blank":
                self.test = False

    def get_element_name(self, element):
        """Determine the preferred selector key using priority: data-test-id > id > name."""
        if element.has_attr("data-test-id"):
            return element["data-test-id"], "data-test-id"
        if element.has_attr("id"):
            return element["id"], "id"
        if element.has_attr("name"):
            return element["name"], "name"
        return None, None

    def get_element_value(self, element):
        """Extract the semantic value for links (href), images (src), or paragraphs (text)."""
        if element.name == "a":
            return element.get("href")
        if element.name == "img":
            return element.get("src")
        if element.name == "p":
            return element.text
        return None

    def to_dict(self):
        """Serialize this element and any nested children into a plain dictionary."""
        data = {
            "selector": self.selector,
            "key": self.key,
            "type": self.type,
            "value": self.value,
            "test": self.test,
        }
        if self.elements:
            data["elements"] = {e.key: e.to_dict() for e in self.elements}
        return data

    @classmethod
    def from_dict(cls, data):
        """Deserialize a PageElement (and optional child hierarchy) from a dictionary."""
        obj = cls()
        obj.key = data.get("key")
        obj.selector = data.get("selector")
        obj.type = data.get("type")
        obj.value = data.get("value")
        obj.test = data["test"] if "test" in data else True
        if "elements" in data:
            obj.elements = [PageElement.from_dict(data["elements"][e]) for e in data["elements"]]
        return obj

    def to_yaml(self, file_path):
        """Persist this element as a YAML document."""
        with open(file_path, "w", encoding="utf-8") as file:
            yaml.dump(self.to_dict(), file, allow_unicode=True)

    @classmethod
    def from_yaml(cls, file_path):
        """Load a PageElement from a YAML file."""
        with open(file_path, "r", encoding="utf-8") as file:
            data = yaml.safe_load(file)
        return cls.from_dict(data)

    def generate_xpath(self):
        """Generate a normalized XPath expression from the element's selector attribute."""
        if self.selector == "id":
            return f'//*[@id="{self.key}"]'
        if self.selector == "data-test-id":
            return f'//*[@data-test-id="{self.key}"]'
        if self.selector == "name":
            return f'//*[@name="{self.key}"]'
        return None

    def get_normalized_key(self):
        """Convert the element key to UPPER_SNAKE_CASE for locators.properties."""
        key = re.sub(r"[-\s]+", "_", self.key)
        key = re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", key)
        return key.upper()

    @staticmethod
    def create_from_soup_element(soup_element):
        """Factory helper creating a PageElement from a BeautifulSoup tag."""
        page_element = PageElement()
        page_element.from_soup_element(soup_element)
        return page_element
