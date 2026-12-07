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
from src.classes.scenario import Scenario
from src.classes.page_element import PageElement

class TestScenario(unittest.TestCase):

    def setUp(self):
        self.scenario_name = "Test Scenario"
        self.scenario = Scenario(self.scenario_name)

    def test_scenario_initialization(self):
        self.assertEqual(self.scenario.name, self.scenario_name)
        self.assertEqual(self.scenario.given_steps, [])
        self.assertEqual(self.scenario.when_steps, [])
        self.assertEqual(self.scenario.then_steps, [])

    def test_add_given(self):
        step = "the user is on the home page"
        self.scenario.add_given(step)
        self.assertIn(step, self.scenario.given_steps)

    def test_add_when(self):
        step = "the user clicks on a button"
        self.scenario.add_when(step)
        self.assertIn(step, self.scenario.when_steps)

    def test_add_then(self):
        step = "the user sees a confirmation message"
        self.scenario.add_then(step)
        self.assertIn(step, self.scenario.then_steps)

    def test_get_scenario_full_text(self):
        self.scenario.add_given("the user is on the home page")
        self.scenario.add_when("the user clicks on a button")
        self.scenario.add_then("the user sees a confirmation message")
        self.scenario.add_then("the button becomes inactive")

        expected_text = (
            f"  Scenario: {self.scenario_name}\n"
            "    Given the user is on the home page\n"
            "    When the user clicks on a button\n"
            "    Then the user sees a confirmation message\n"
            "    And the button becomes inactive\n"
        )

        self.assertEqual(self.scenario.get_scenario_full_text(), expected_text)

    def test_scenario_with_multiple_steps(self):
        self.scenario.add_given("the user is logged in")
        self.scenario.add_given("the user is on the home page")
        self.scenario.add_when("the user clicks on a button")
        self.scenario.add_when("the popup appears")
        self.scenario.add_then("the user sees a confirmation message")
        self.scenario.add_then("the button becomes inactive")

        expected_text = (
            f"  Scenario: {self.scenario_name}\n"
            "    Given the user is logged in\n"
            "    And the user is on the home page\n"
            "    When the user clicks on a button\n"
            "    And the popup appears\n"
            "    Then the user sees a confirmation message\n"
            "    And the button becomes inactive\n"
        )

        self.assertEqual(self.scenario.get_scenario_full_text(), expected_text)

    def test_scenario_for_link(self):
        element = PageElement(key="login_link", value="http://example.com/login")
        scenario = Scenario.for_link(element)
        self.assertEqual(scenario.name, "Interaction with login_link link")
        self.assertIn("the user clicks on element \"login_link\"", scenario.when_steps)
        self.assertIn("the user waits for page to load", scenario.when_steps)
        self.assertIn("the user is at url \"http://example.com/login\"", scenario.then_steps)

    def test_scenario_for_button(self):
        element = PageElement(key="submit_button")
        scenario = Scenario.for_button(element)
        self.assertEqual(scenario.name, "Interaction with submit_button button")
        self.assertIn("the user clicks on element \"submit_button\"", scenario.when_steps)
        self.assertIn("the user waits for page to load", scenario.when_steps)
        self.assertIn("the user can see element \"submit_button\"", scenario.then_steps)

    def test_scenario_for_paragraph(self):
        element = PageElement(key="welcome_text")
        scenario = Scenario.for_paragraph(element)
        self.assertEqual(scenario.name, "Visibility of welcome_text paragraph")
        self.assertIn("the user can see element \"welcome_text\"", scenario.then_steps)

    def test_scenario_for_image(self):
        element = PageElement(key="logo_image")
        scenario = Scenario.for_image(element)
        self.assertEqual(scenario.name, "Visibility of logo_image image")
        self.assertIn("the user can see element \"logo_image\"", scenario.then_steps)

if __name__ == "__main__":
    unittest.main()
