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
import os
import yaml
from src.classes.page_element import PageElement

class TestPageElement(unittest.TestCase):

    def setUp(self):
        self.html = """
        <div>
            <p id="paragraph">Some text</p>
            <input name="input_name"/>
        </div>
        """
        self.soup = BeautifulSoup(self.html, 'html.parser')
        self.element_with_id = self.soup.find(id="paragraph")
        self.element_with_name = self.soup.find(name="input", attrs={"name": "input_name"})

        self.file_path = 'test_element.yaml'

    def tearDown(self):
        if os.path.exists(self.file_path):
            os.remove(self.file_path)

    def test_from_soup_element_with_id(self):
        page_element = PageElement(self.element_with_id)
        self.assertEqual(page_element.key, 'paragraph')
        self.assertEqual(page_element.selector, 'id')
        self.assertEqual(page_element.type, 'p')

    def test_from_soup_element_with_name(self):
        page_element = PageElement(self.element_with_name)
        self.assertEqual(page_element.key, 'input_name')
        self.assertEqual(page_element.selector, 'name')
        self.assertEqual(page_element.type, 'input')

    def test_to_dict(self):
        page_element = PageElement(self.element_with_id)
        expected_dict = {
            'selector': 'id',
            'key': 'paragraph',
            'type': 'p',
            'value': 'Some text',
            'test': True,
        }
        self.assertEqual(page_element.to_dict(), expected_dict)

    def test_from_dict(self):
        data = {
            'selector': 'id',
            'key': 'paragraph',
            'type': 'p',
            'value': None,
        }
        page_element = PageElement.from_dict(data)
        self.assertEqual(page_element.selector, data['selector'])
        self.assertEqual(page_element.key, data['key'])
        self.assertEqual(page_element.type, data['type'])
        self.assertEqual(page_element.test, True)

    
    def test_from_dict_2(self):
        data = {
            'selector': 'id',
            'key': 'paragraph',
            'type': 'p',
            'value': None,
            'test': False
        }
        page_element = PageElement.from_dict(data)
        self.assertEqual(page_element.selector, data['selector'])
        self.assertEqual(page_element.key, data['key'])
        self.assertEqual(page_element.type, data['type'])
        self.assertEqual(page_element.test, data['test'])

    def test_to_yaml(self):
        page_element = PageElement(self.element_with_id)
        page_element.to_yaml(self.file_path)
        with open(self.file_path, 'r') as file:
            content = yaml.safe_load(file)
        self.assertEqual(content, page_element.to_dict())

    def test_from_yaml(self):
        data = {
            'selector': 'id',
            'key': 'paragraph',
            'type': 'p',
            'value': None,
        }
        with open(self.file_path, 'w') as file:
            yaml.dump(data, file)
        
        page_element = PageElement.from_yaml(self.file_path)
        self.assertEqual(page_element.selector, data['selector'])
        self.assertEqual(page_element.key, data['key'])
        self.assertEqual(page_element.type, data['type'])

    def test_element_without_identifiable_attributes(self):
        element = self.soup.find('div')
        page_element = PageElement(element)
        self.assertIsNone(page_element.key)
        self.assertIsNone(page_element.selector)
        self.assertEqual(page_element.type, 'div')

    def test_generate_xpath(self):
        page_element = PageElement(self.element_with_id)
        expected_xpath = '//*[@id="paragraph"]'
        self.assertEqual(page_element.generate_xpath(), expected_xpath)

    def test_child_elements_handling(self):
        parent_page_element = PageElement(self.element_with_id)
        child_page_element = PageElement(self.element_with_name)
        parent_page_element.add_element(child_page_element)

        self.assertIn(child_page_element, parent_page_element.elements)

    def test_key_normalization(self):
        raw_key = "Some-Key With Spaces"
        page_element = PageElement(key=raw_key)
        expected_normalized_key = "SOME_KEY_WITH_SPACES"

        self.assertEqual(page_element.get_normalized_key(), expected_normalized_key)

    def test_missing_href_or_src_does_not_raise(self):
        soup = BeautifulSoup('<a id="empty-link">Click</a><img id="empty-img"/>', 'html.parser')
        link_el = PageElement(soup.find(id="empty-link"))
        img_el = PageElement(soup.find(id="empty-img"))
        self.assertIsNone(link_el.value)
        self.assertIsNone(img_el.value)



if __name__ == "__main__":
    unittest.main()
