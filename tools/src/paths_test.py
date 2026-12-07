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
from src import paths


class TestPaths(unittest.TestCase):
    def test_paths_resolve_relative_to_repository(self):
        self.assertEqual(paths.TOOLS_DIR.name, "tools")
        self.assertTrue((paths.PROJECT_ROOT / "pom.xml").exists())
        self.assertEqual(
            paths.LOCATORS_FILE,
            paths.PROJECT_ROOT / "src" / "test" / "resources" / "locators" / "locators.properties",
        )
        self.assertEqual(
            paths.FEATURES_DIR,
            paths.PROJECT_ROOT / "src" / "test" / "resources" / "features",
        )
        self.assertEqual(paths.PAGES_DIR, paths.WORKSPACE_DIR / "pages")
        self.assertEqual(paths.SECTIONS_DIR, paths.WORKSPACE_DIR / "sections")
        self.assertEqual(paths.FORMS_DIR, paths.WORKSPACE_DIR / "forms")


if __name__ == "__main__":
    unittest.main()
