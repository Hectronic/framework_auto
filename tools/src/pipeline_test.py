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

import io
import tempfile
import unittest
from contextlib import redirect_stdout
from pathlib import Path
from unittest.mock import patch

import analyzer
import generate_locators
import generate_tests
from src.classes.definition_file import DefinitionFile
from src.classes.form_file import FormFile
from src.classes.page_file import PageFile
from src.classes.section_file import SectionFile


class TestToolsPipeline(unittest.TestCase):
    def test_locators_and_feature_generation_with_forms_and_placeholders(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp_path = Path(tmp)
            pages_dir = tmp_path / "pages"
            sections_dir = tmp_path / "sections"
            forms_dir = tmp_path / "forms"
            features_dir = tmp_path / "features"
            locators_file = tmp_path / "locators.properties"
            uris_file = tmp_path / "uris.properties"
            uris_file.write_text("home = /\ncontact = /contact\n", encoding="utf-8")

            section = SectionFile("footer", base_dir=str(sections_dir))
            section.add_element(
                {
                    "key": "footer-contact",
                    "selector": "data-test-id",
                    "type": "a",
                    "value": "https://example.com/contact",
                    "test": True,
                }
            )
            section.save()

            form = FormFile("contact-form", base_dir=str(forms_dir))
            form.add_element(
                {
                    "key": "email-input",
                    "selector": "id",
                    "type": "input",
                    "value": None,
                    "test": True,
                }
            )
            form.add_element(
                {
                    "key": "submit-btn",
                    "selector": "data-test-id",
                    "type": "button",
                    "value": None,
                    "test": True,
                }
            )
            form.save()

            page = PageFile("sample_page", url="https://example.com/", directory=str(pages_dir))
            page.sections = ["footer"]
            page.forms = ["contact-form"]
            page.elements = {
                "hero-title": {
                    "key": "hero-title",
                    "selector": "data-test-id",
                    "type": "p",
                    "value": "Welcome",
                    "test": True,
                }
            }
            page.save()

            generate_locators.main(
                pages_dir=pages_dir,
                sections_dir=sections_dir,
                locators_file=locators_file,
                forms_dir=forms_dir,
            )

            locators_text = locators_file.read_text(encoding="utf-8")
            self.assertIn('HERO_TITLE = //*[@data-test-id="hero-title"]', locators_text)
            self.assertIn('FOOTER_CONTACT = //*[@data-test-id="footer-contact"]', locators_text)
            self.assertIn('EMAIL_INPUT = //*[@id="email-input"]', locators_text)
            self.assertIn('SUBMIT_BTN = //*[@data-test-id="submit-btn"]', locators_text)

            definition = DefinitionFile("sample_page", url="https://example.com/")
            loaded_page = PageFile("sample_page", directory=str(pages_dir))
            loaded_page.load()

            placeholders = generate_tests.load_uri_placeholders(uris_file)

            # Dry-run should emit Gherkin without writing to disk
            buf = io.StringIO()
            with redirect_stdout(buf):
                dry_text = generate_tests.generate_feature(
                    loaded_page,
                    definition,
                    sections_dir=sections_dir,
                    features_dir=features_dir,
                    forms_dir=forms_dir,
                    dry_run=True,
                    uri_placeholders=placeholders,
                )
            self.assertFalse((features_dir / "sample_page.feature").exists())
            self.assertIn('Given the user is at "home"', dry_text)
            self.assertIn('Then the user is at url "contact"', dry_text)
            self.assertIn("Scenario: Visibility of form contact-form", dry_text)
            self.assertIn('the user can see element "email-input"', dry_text)
            self.assertIn('the user can see element "submit-btn"', dry_text)

            # Normal write creates the file cleanly
            generate_tests.generate_feature(
                loaded_page,
                definition,
                sections_dir=sections_dir,
                features_dir=features_dir,
                forms_dir=forms_dir,
                dry_run=False,
                uri_placeholders=placeholders,
            )
            feature_path = features_dir / "sample_page.feature"
            self.assertTrue(feature_path.exists())
            feature_text = feature_path.read_text(encoding="utf-8")
            self.assertIn("@autogenerated", feature_text)
            self.assertIn('When the user clicks on element "footer-contact"', feature_text)
            self.assertIn('Then the user can see element "hero-title"', feature_text)
            self.assertNotIn("Scenario: Close browser", feature_text)

    def test_analyzer_spa_render_mode_delegates_to_headless_renderer(self):
        fake_html = '<html><body><div data-test-id="spa-root"><p id="spa-msg">Rendered</p></div></body></html>'
        with patch.object(analyzer, "fetch_rendered_html", return_value=fake_html) as mock_render:
            soup = analyzer.fetch_page_content("https://spa.example.com", render=True)
            mock_render.assert_called_once_with("https://spa.example.com")
            self.assertEqual(soup.find(id="spa-msg").text, "Rendered")


if __name__ == "__main__":
    unittest.main()
