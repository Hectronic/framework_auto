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

import unittest
from bs4 import BeautifulSoup
from src.classes.page_element import PageElement
from src.element_processor import (
    process_element_flat,
    process_child_elements,
    process_element_hierarchy,
    process_all_elements_hierarchical,
)

class TestElementProcessing(unittest.TestCase):

    def setUp(self):
        self.html = """
        <div id="main">
            <div id="nested">
                <span data-test-id="child1">Child 1</span>
                <span data-test-id="child2">Child 2</span>
            </div>
            <p id="paragraph">Texto</p>
        </div>
        """
        self.soup = BeautifulSoup(self.html, 'html.parser')
        self.ignore_criteria = {'sections': [], 'forms': [], 'ignore': []}

    def test_process_element_flat(self):
        paragraph = self.soup.find(id="paragraph")
        processed_element = process_element_flat(paragraph, self.ignore_criteria)
        self.assertIsInstance(processed_element, PageElement)
        self.assertEqual(processed_element.key, 'paragraph')

    def test_process_child_elements(self):
        nested_div = self.soup.find(id="nested")
        known_elements = set()
        children = process_child_elements(nested_div, known_elements, self.ignore_criteria['sections'], self.ignore_criteria['forms'])
        self.assertEqual(len(children), 2)

    def test_process_element_hierarchy(self):
        main_div = self.soup.find(id="main")
        known_elements = set()
        hierarchical_element = process_element_hierarchy(main_div, known_elements, self.ignore_criteria['sections'], self.ignore_criteria['forms'])
        self.assertIsInstance(hierarchical_element, PageElement)
        self.assertEqual(len(hierarchical_element.elements), 2)

    def test_process_all_elements_hierarchical(self):
        all_elements = self.soup.find_all()
        hierarchical_elements = process_all_elements_hierarchical(all_elements, self.ignore_criteria['forms'], self.ignore_criteria['sections'])
        self.assertIn('main', hierarchical_elements)
        self.assertIn('nested', hierarchical_elements['main']['elements'])


if __name__ == "__main__":
    unittest.main()
