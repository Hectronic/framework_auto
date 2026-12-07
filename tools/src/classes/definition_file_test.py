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
import yaml
from src.classes.definition_file import DefinitionFile

class TestDefinitionFile(unittest.TestCase):

    def setUp(self):
        """Preparación inicial para las pruebas"""
        self.page_name = "test_page"
        self.definition = DefinitionFile(self.page_name)

        # El directorio de definiciones está un nivel por encima del directorio actual
        self.base_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), os.pardir, os.pardir))
        self.test_dir = os.path.join(self.base_dir, "definitions")
        self.file_path = os.path.join(self.test_dir, f"{self.page_name}_definition.yaml")

        # Crear el directorio de definiciones si no existe
        if not os.path.exists(self.test_dir):
            os.makedirs(self.test_dir)

    def tearDown(self):
        """Limpieza después de la prueba"""
        if os.path.exists(self.file_path):
            os.remove(self.file_path)

    def test_save(self):
        """Prueba el guardado de un archivo de definición."""
        self.definition.url = "http://testurl.com"
        self.definition.sections = {"test_section": "test_id"}
        self.definition.save()

        self.assertTrue(os.path.exists(self.file_path))

        with open(self.file_path, 'r') as file:
            content = yaml.safe_load(file)
            self.assertEqual(self.definition.page_name, content['page_name'])
            self.assertEqual(self.definition.url, content['url'])
            self.assertEqual(self.definition.sections, content['sections'])

    def test_load_existing_file(self):
        """Prueba la carga de un archivo de definición existente."""
        initial_data = {
            'page_name': self.page_name,
            'url': 'http://testurl.com',
            'sections': {"test_section": "test_id"}
        }

        # Escribimos los datos iniciales en el archivo
        with open(self.file_path, 'w') as file:
            yaml.dump(initial_data, file)

        self.definition.load()
        self.assertEqual(self.definition.page_name, initial_data['page_name'])
        self.assertEqual(self.definition.url, initial_data['url'])
        self.assertEqual(self.definition.sections, initial_data['sections'])

    def test_load_non_existent_file(self):
        """Prueba la carga de un archivo de definición que no existe."""
        if os.path.exists(self.file_path):
            os.remove(self.file_path)

        self.definition.load()  # No debería fallar si el archivo no existe, solo no carga datos.
        self.assertFalse(os.path.exists(self.file_path))  # No debería crear un archivo automáticamente.

    def test_validate_empty_page_name(self):
        """Prueba que la función validate() raisea una excepción ValueError si el atributo page_name está vacío."""

        with self.assertRaises(ValueError):
            self.definition.validate()

    def test_validate_empty_url(self):
        """Prueba que la función validate() raisea una excepción ValueError si el atributo url está vacío."""

        self.definition.url = ""

        with self.assertRaises(ValueError):
            self.definition.validate()

    def test_save_creates_new_file(self):
        """Prueba que la función save() crea un nuevo archivo de definición si no existe."""

        if os.path.exists(self.file_path):
            os.remove(self.file_path)

        self.definition.url = "http://testurl.com"
        self.definition.sections = {"test_section": "test_id"}
        self.definition.save()

        self.assertTrue(os.path.exists(self.file_path))

    def test_load_non_existent_file_returns_none(self):
        """Prueba que la función load() devuelve None si el archivo de definición no existe."""

        if os.path.exists(self.file_path):
            os.remove(self.file_path)

        definition = self.definition.load()

        self.assertIsNone(definition)

    def test_save_with_ignore(self):
        """Prueba el guardado de un archivo de definición incluyendo la lista de ignorar."""
        self.definition.url = "http://testurl.com"
        self.definition.sections = {"test_section": "test_id"}
        self.definition.ignore = ["ignore_id1", "ignore_id2"]  # Añadir datos de prueba
        self.definition.save()

        self.assertTrue(os.path.exists(self.file_path))

        with open(self.file_path, 'r') as file:
            content = yaml.safe_load(file)
            self.assertEqual(self.definition.ignore, content['ignore'])

    def test_load_existing_file_with_ignore(self):
        """Prueba la carga de un archivo de definición existente que incluye la lista de ignorar."""
        initial_data = {
            'page_name': self.page_name,
            'url': 'http://testurl.com',
            'sections': {"test_section": "test_id"},
            'ignore': ["ignore_id1", "ignore_id2"]
        }

        with open(self.file_path, 'w') as file:
            yaml.dump(initial_data, file)

        self.definition.load()
        self.assertEqual(self.definition.ignore, initial_data['ignore'])

    def test_add_ignore(self):
        """Prueba la adición de un ID a la lista de ignorar."""
        self.definition.ignore.append("new_ignore_id")
        self.assertIn("new_ignore_id", self.definition.ignore)

    def test_remove_ignore(self):
        """Prueba la eliminación de un ID de la lista de ignorar."""
        self.definition.ignore = ["ignore_id1", "ignore_id2"]
        self.definition.ignore.remove("ignore_id1")
        self.assertNotIn("ignore_id1", self.definition.ignore)

if __name__ == "__main__":
    unittest.main()
