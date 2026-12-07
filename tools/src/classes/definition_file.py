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

"""Page definition YAML model (`tools/definitions/<page>_definition.yaml`)."""

import os
from typing import Dict, List, Optional

import yaml

from src.paths import DEFINITIONS_DIR


class DefinitionFile:
    """Represents a page analysis definition specifying URL, reusable sections, and ignored IDs."""

    def __init__(
        self,
        page_name: str,
        url: Optional[str] = None,
        definitions_dir: Optional[str] = None,
    ):
        self.page_name = page_name
        self.url = url
        self.sections: Dict[str, str] = {}
        self.ignore: List[str] = []
        self.definitions_dir = str(definitions_dir or DEFINITIONS_DIR)

    def create_definitions_dir(self) -> None:
        """Ensure the definitions directory exists on disk."""
        os.makedirs(self.definitions_dir, exist_ok=True)

    def validate(self) -> None:
        """Validate required fields before persisting the definition file."""
        if not self.page_name:
            raise ValueError("The page name is required.")
        if not self.url or not self.url.startswith("http"):
            raise ValueError("The URL must start with http or https.")

    def save(self) -> None:
        """Validate and write the page definition to YAML."""
        self.validate()
        self.create_definitions_dir()
        data = {
            "page_name": self.page_name,
            "url": self.url,
            "sections": self.sections,
            "ignore": self.ignore,
        }
        file_path = os.path.join(self.definitions_dir, f"{self.page_name}_definition.yaml")
        with open(file_path, "w", encoding="utf-8") as file:
            yaml.dump(data, file)

    def load(self) -> None:
        """Load an existing page definition from YAML if present."""
        self.create_definitions_dir()
        file_path = os.path.join(self.definitions_dir, f"{self.page_name}_definition.yaml")
        if os.path.exists(file_path):
            with open(file_path, "r", encoding="utf-8") as file:
                data = yaml.safe_load(file) or {}
                self.page_name = data.get("page_name", "")
                self.url = data.get("url", "")
                self.sections = data.get("sections", {})
                self.ignore = data.get("ignore", [])
