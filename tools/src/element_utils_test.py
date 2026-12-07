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
from src.element_utils import is_top_level_element, get_first_identifiable_ancestor, is_top_level_element_hierarchy

class TestElementsUtils(unittest.TestCase):

    def setUp(self):
        self.html = """
        <div>
            <p id="paragraph">Some text</p>
            <div id="nested">
                <span name="testSpan">Test</span>
                <span data-test-id="testSpan2">Test2</span>
            </div>
        </div>
        """
        self.soup = BeautifulSoup(self.html, 'html.parser')

    def test_is_top_level_element(self):
        paragraph = self.soup.find(id="paragraph")
        nested_div = self.soup.find(id="nested")
        test_span = self.soup.find(name="testSpan")
        self.assertTrue(is_top_level_element(paragraph))
        self.assertTrue(is_top_level_element(nested_div))
        self.assertFalse(is_top_level_element(test_span))

    def test_get_first_identifiable_ancestor(self):
        span = self.soup.find("span", {"data-test-id": "testSpan2"})
        ancestor = get_first_identifiable_ancestor(span)
        self.assertEqual(ancestor['id'], 'nested')

    def test_is_top_level_element_hierarchy(self):
        span = self.soup.find("span", {"data-test-id": "testSpan2"})
        nested_div = self.soup.find(id="nested")
        self.assertTrue(is_top_level_element_hierarchy(span, nested_div))

if __name__ == '__main__':
    unittest.main()
