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

"""Gherkin Scenario builder with factory presets matching Java BasicSteps/NavigationSteps."""

from src.classes.page_element import PageElement


class Scenario:
    """Represents a single Cucumber Scenario with Given, When, and Then step lists."""

    def __init__(self, name):
        self.name = name
        self.given_steps = []
        self.when_steps = []
        self.then_steps = []

    def add_given(self, step):
        """Append a Given precondition step."""
        self.given_steps.append(step)

    def add_when(self, step):
        """Append a When action step."""
        self.when_steps.append(step)

    def add_then(self, step):
        """Append a Then assertion step."""
        self.then_steps.append(step)

    @staticmethod
    def _format_steps(steps, step_type):
        """Render a step group using 'And' for consecutive steps of the same clause."""
        if not steps:
            return ""
        formatted_steps = f"    {step_type} {steps[0]}\n"
        for step in steps[1:]:
            formatted_steps += f"    And {step}\n"
        return formatted_steps

    def get_scenario_full_text(self):
        """Render this scenario as formatted Gherkin text."""
        scenario_text = f"  Scenario: {self.name}\n"
        scenario_text += self._format_steps(self.given_steps, "Given")
        scenario_text += self._format_steps(self.when_steps, "When")
        scenario_text += self._format_steps(self.then_steps, "Then")
        return scenario_text

    @staticmethod
    def for_link(element: PageElement):
        """Build a navigation scenario verifying that clicking a link reaches its target URL."""
        scenario = Scenario(f"Interaction with {element.key} link")
        scenario.add_when(f'the user clicks on element "{element.key}"')
        scenario.add_when("the user waits for page to load")
        scenario.add_then(f'the user is at url "{element.value}"')
        return scenario

    @staticmethod
    def for_button(element: PageElement):
        """Build a basic interaction scenario for a clickable button element."""
        scenario = Scenario(f"Interaction with {element.key} button")
        scenario.add_when(f'the user clicks on element "{element.key}"')
        scenario.add_when("the user waits for page to load")
        scenario.add_then(f'the user can see element "{element.key}"')
        return scenario

    @staticmethod
    def for_paragraph(element: PageElement):
        """Build a visibility scenario for a paragraph element."""
        scenario = Scenario(f"Visibility of {element.key} paragraph")
        scenario.add_then(f'the user can see element "{element.key}"')
        return scenario

    @staticmethod
    def for_image(element: PageElement):
        """Build a visibility scenario for an image element."""
        scenario = Scenario(f"Visibility of {element.key} image")
        scenario.add_then(f'the user can see element "{element.key}"')
        return scenario

    @staticmethod
    def close_browser():
        """Build an explicit browser-closing scenario (optional since Hooks.@After handles teardown)."""
        scenario = Scenario("Close browser")
        scenario.add_then("the user closes the browser")
        return scenario
