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
import shutil
import tempfile
from src.classes.form_file import FormFile
from src.classes.page_element import PageElement

class TestFormFile(unittest.TestCase):

    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.form_name = "test_form"
        self.form_file = FormFile(self.form_name, base_dir=self.test_dir)
        self.file_path = self.form_file.file_path

    def tearDown(self):
        shutil.rmtree(self.test_dir, ignore_errors=True)

    def test_initialization(self):
        """Prueba la inicialización correcta de FormFile."""
        self.assertEqual(self.form_file.form_name, self.form_name)
        self.assertTrue(os.path.exists(self.test_dir))

    def test_save_and_load(self):
        test_element = PageElement(key='email', selector='input[type="email"]', type='input')
        self.form_file.add_element(test_element)
        self.form_file.save()

        new_form_file = FormFile(self.form_file.form_name, base_dir=self.test_dir)
        new_form_file.load()        

        found = any(elem.key == test_element.key and elem.selector == test_element.selector and elem.type == test_element.type for elem in new_form_file.elements)
        self.assertTrue(found)

    def test_add_element(self):
        """Prueba añadiendo un nuevo elemento al formulario."""
        element = {'key': 'submit', 'selector': 'button[type="submit"]', 'type': 'button'}
        self.form_file.add_element(element)
        self.assertIn(element, self.form_file.elements)

    def test_remove_element(self):
        """Prueba la eliminación de un elemento del formulario."""
        element = {'key': 'cancel', 'selector': 'button[type="cancel"]', 'type': 'button'}
        self.form_file.add_element(element)
        self.form_file.remove_element('cancel')
        self.assertNotIn(element, self.form_file.elements)

    # Puedes agregar más pruebas para cubrir todos los métodos de la clase FormFile

if __name__ == "__main__":
    unittest.main()
