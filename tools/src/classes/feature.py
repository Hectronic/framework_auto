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

"""Gherkin Feature builder and serializer for Cucumber test generation."""


class Feature:
    """Represents a Cucumber .feature file with tags, background steps, and scenarios."""

    def __init__(self, name, tags=None, background_steps=None):
        self.name = name
        self.tags = tags if tags else []
        self.background_steps = background_steps if background_steps else []
        self.scenarios = []

    def add_tag(self, tag):
        """Add a tag (without leading '@') if not already present."""
        if tag not in self.tags:
            self.tags.append(tag)

    def add_background_step(self, step):
        """Append a Gherkin step line to the Feature Background section."""
        self.background_steps.append(step)

    def add_scenario(self, scenario):
        """Append a Scenario instance to this feature."""
        self.scenarios.append(scenario)

    def get_feature_text(self):
        """Render the complete Gherkin text for this feature."""
        feature_text = ""
        if self.tags:
            feature_text += " ".join([f"@{tag}" for tag in self.tags]) + "\n"
        feature_text += f"Feature: {self.name}\n\n"

        if self.background_steps:
            feature_text += "  Background:\n"
            for step in self.background_steps:
                feature_text += f"    {step}\n"
            feature_text += "\n"

        for scenario in self.scenarios:
            feature_text += scenario.get_scenario_full_text() + "\n\n"

        return feature_text

    def save_to_file(self, filepath):
        """Write the rendered Gherkin feature text to filepath."""
        with open(filepath, "w", encoding="utf-8") as file:
            file.write(self.get_feature_text())

    def __str__(self):
        return self.get_feature_text()
