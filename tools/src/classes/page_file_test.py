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

from io import StringIO
import unittest
from unittest.mock import patch, mock_open

import yaml
from src.classes.page_file import PageFile
from src.classes.page_element import PageElement 

class TestPageFile(unittest.TestCase):

    def setUp(self):
        """Define los objetos de prueba que se utilizarán en las pruebas."""
        self.page_file = PageFile("test_page", "http://example.com")

    def test_init(self):
        """Prueba que los objetos se inicializan correctamente."""
        self.assertEqual(self.page_file.page_name, "test_page")
        self.assertEqual(self.page_file.url, "http://example.com")
        self.assertEqual(self.page_file.directory, "pages")

    def test_load_file_exists(self):
        """Prueba el método load cuando el archivo existe."""
        mock_data = yaml.dump({
            'url': 'http://example.com',
            'elements': [],
            'sections': []
        })
        with patch('os.path.exists', return_value=True):
            with patch('builtins.open', mock_open(read_data=mock_data)):
                self.page_file.load()
                self.assertEqual(self.page_file.url, 'http://example.com')

    def test_save(self):
        """Prueba el método save."""
        with patch('builtins.open', mock_open()) as mocked_file:
            with patch('os.makedirs', return_value=True):
                self.page_file.save()
                mocked_file.assert_called_once_with('pages/test_page.yaml', 'w')

    def test_add_element_with_dict(self):
        """Prueba añadiendo un elemento utilizando un diccionario."""
        element_dict = {'key': 'value'}
        self.page_file.add_element(element_dict)
        self.assertIn(element_dict, self.page_file.elements)

    def test_add_element_with_object(self):
        """Prueba añadiendo un elemento utilizando un objeto PageElement."""
        element = PageElement(key='element_key', selector='element_selector', type='element_type')
        self.page_file.add_element(element)
        self.assertIn(element.to_dict(), self.page_file.elements)

    def test_remove_element(self):
        """Prueba la eliminación de un elemento de la página."""
        element = {'key': 'element_key', 'selector': 'element_selector', 'type': 'element_type'}
        self.page_file.elements.append(element)
        self.page_file.remove_element('element_key')
        self.assertNotIn(element, self.page_file.elements)

    def test_add_section(self):
        """Prueba añadir una sección a la página."""
        self.page_file.add_section('new_section')
        self.assertIn('new_section', self.page_file.sections)

    def test_remove_section(self):
        """Prueba la eliminación de una sección de la página."""
        self.page_file.sections.append('old_section')
        self.page_file.remove_section('old_section')
        self.assertNotIn('old_section', self.page_file.sections)

    def test_save_hierarchical(self):
        """Prueba el método save_hierarchical."""
        with patch('builtins.open', mock_open()) as mocked_file:
            with patch('os.makedirs', return_value=True):
                self.page_file.save_hierarchical()
                mocked_file.assert_called_once_with('pages/test_page_hierarchical.yaml', 'w')

    def test_add_form(self):
        """Prueba añadir un formulario a la página."""
        self.page_file.add_form('new_form')
        self.assertIn('new_form', self.page_file.forms)

    def test_remove_form(self):
        """Prueba la eliminación de un formulario de la página."""
        self.page_file.forms.append('old_form')
        self.page_file.remove_form('old_form')
        self.assertNotIn('old_form', self.page_file.forms)



if __name__ == '__main__':
    unittest.main()
