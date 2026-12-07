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
import os
import tempfile
import shutil
import yaml
from src.classes.section_file import SectionFile
from src.classes.page_element import PageElement

class TestSectionFile(unittest.TestCase):

    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.section_name = "test_section"
        self.section = SectionFile(self.section_name, base_dir=self.test_dir)
        self.file_path = self.section.file_path

    def tearDown(self):
        shutil.rmtree(self.test_dir)

    def test_create_definitions_dir(self):
        self.section.create_definitions_dir()
        self.assertTrue(os.path.exists(self.test_dir))

    def test_save(self):
        element = PageElement(key='title', selector='h1.title', type='text')
        self.section.add_element(element)
        self.section.save()

        self.assertTrue(os.path.exists(self.file_path))
        with open(self.file_path, 'r') as file:
            content = yaml.safe_load(file)
            self.assertIn(element.to_dict(), content['elements'])


    def test_load_existing_file(self):
        """Prueba la carga de un archivo de sección existente."""
        initial_elements = [
            {
                'key': 'title',
                'selector': 'h1.title',
                'type': 'text',
                'test': True,  # Asumiendo un valor predeterminado para 'test'
                'value': None  # Asumiendo un valor predeterminado para 'value'
            }
        ]
        initial_data = {
            'elements': initial_elements
        }

        with open(self.file_path, 'w') as file:
            yaml.dump(initial_data, file)

        self.section.load()
        self.assertEqual(self.section.elements[0].to_dict(), initial_elements[0])


    def test_add_element(self):
        element = PageElement(key='title', selector='h1.title', type='text')
        self.section.add_element(element)
        self.assertIn(element, self.section.elements)

    def test_remove_element(self):
        element = PageElement(key='title', selector='h1.title', type='text')
        self.section.add_element(element)
        self.section.remove_element('title')
        self.assertNotIn(element, self.section.elements)

    def test_update_element(self):
        old_element = PageElement(key='title', selector='h1.title', type='text')
        self.section.add_element(old_element)
        new_element = PageElement(key='title', selector='h2.subtitle', type='text')
        self.section.update_element('title', new_element)

        self.assertNotIn(old_element, self.section.elements)
        self.assertIn(new_element, self.section.elements)

    def test_set_root_element(self):
        root_element = PageElement(key='root', selector='div.root', type='container')
        self.section.set_root_element(root_element)
        self.assertEqual(self.section.root_element, root_element)

    def test_to_dict(self):
        root_element = PageElement(key='root', selector='div.root', type='container')
        self.section.set_root_element(root_element)
        element = PageElement(key='title', selector='h1.title', type='text')
        self.section.add_element(element)

        section_dict = self.section.to_dict()
        expected_dict = {
            'root_element': root_element.to_dict(),
            'elements': [element.to_dict()],
        }
        self.assertEqual(section_dict, expected_dict)

if __name__ == "__main__":
    unittest.main()
