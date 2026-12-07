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

"""HTML page analyzer supporting static HTTP fetching and optional SPA headless rendering."""

import argparse
import logging
import sys
from pathlib import Path

import requests
from bs4 import BeautifulSoup

TOOLS_ROOT = Path(__file__).resolve().parent
if str(TOOLS_ROOT) not in sys.path:
    sys.path.insert(0, str(TOOLS_ROOT))

from src.classes.definition_file import DefinitionFile
from src.classes.form_file import FormFile
from src.classes.page_file import PageFile
from src.classes.section_file import SectionFile
from src.element_processor import (
    process_all_elements_flat,
    process_all_elements_hierarchical,
    process_element_flat,
)
from src.element_utils import extract_elements
from src.paths import FORMS_DIR, LOG_FILE, PAGES_DIR, SECTIONS_DIR, WORKSPACE_DIR

WORKSPACE_DIR.mkdir(parents=True, exist_ok=True)
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    handlers=[
        logging.StreamHandler(sys.stdout),
        logging.FileHandler(LOG_FILE, mode="w"),
    ],
)
logger = logging.getLogger(__name__)


def fetch_rendered_html(url, timeout_ms=30000):
    """Render a JavaScript-driven page via Playwright or Selenium and return its DOM HTML."""
    try:
        from playwright.sync_api import sync_playwright  # type: ignore

        with sync_playwright() as p:
            browser = p.chromium.launch(headless=True)
            try:
                page = browser.new_page()
                page.goto(url, wait_until="networkidle", timeout=timeout_ms)
                return page.content()
            finally:
                browser.close()
    except ImportError:
        pass

    try:
        from selenium import webdriver  # type: ignore
        from selenium.webdriver.chrome.options import Options  # type: ignore

        options = Options()
        options.add_argument("--headless=new")
        options.add_argument("--no-sandbox")
        options.add_argument("--disable-dev-shm-usage")
        driver = webdriver.Chrome(options=options)
        try:
            driver.set_page_load_timeout(max(1, timeout_ms // 1000))
            driver.get(url)
            return driver.page_source
        finally:
            driver.quit()
    except ImportError as exc:
        raise RuntimeError(
            "Headless SPA rendering requires optional dependency 'playwright' or 'selenium'. "
            "Install with: pip install 'tools/[spa]' (and 'playwright install chromium') "
            "or pip install 'tools/[selenium]'."
        ) from exc


def fetch_page_content(url, render=False):
    """Fetch HTML content from the given URL (optionally rendering JavaScript for SPAs)."""
    if render:
        try:
            logger.info("Rendering SPA DOM in headless browser for %s", url)
            html = fetch_rendered_html(url)
            return BeautifulSoup(html, "html.parser")
        except Exception as e:
            logger.error("Failed to render %s: %s", url, e)
            sys.exit(1)

    try:
        response = requests.get(url, timeout=30)
        response.raise_for_status()
        return BeautifulSoup(response.text, "html.parser")
    except requests.RequestException as e:
        logger.error("Failed to fetch %s: %s", url, e)
        sys.exit(1)


def process_forms(soup, forms_dir=FORMS_DIR):
    """Extract identifiable HTML forms and persist them as YAML files."""
    forms = []
    forms_ids = []
    for form in soup.find_all("form"):
        form_id = form.get("id") or form.get("name") or form.get("data-test-id")
        if form_id:
            form_file = FormFile(form_id, base_dir=str(forms_dir))
            forms.append(form_file)
            forms_ids.append(form_id)
            for element in form.find_all():
                page_element = process_element_flat(element)
                if page_element:
                    if page_element.key:
                        forms_ids.append(page_element.key)
                    form_file.add_element(page_element)
            form_file.save()
    return forms, forms_ids


def process_sections(soup, definition, sections_dir=SECTIONS_DIR):
    """Extract configured reusable sections from the page definition."""
    sections = []
    sections_and_childs_names = []

    for section_name, identifier in definition.sections.items():
        section_elements = (
            soup.find_all(id=identifier)
            + soup.find_all(attrs={"data-test-id": identifier})
            + soup.find_all(name=identifier)
        )
        sections.append(section_name)
        sections_and_childs_names.append(identifier)
        for section in section_elements:
            section_file = SectionFile(section_name, base_dir=str(sections_dir))
            root_element = process_element_flat(section)
            if root_element:
                section_file.set_root_element(root_element.to_dict())
                section_children = {}
                for element in section.find_all():
                    page_element = process_element_flat(element)
                    if (
                        page_element
                        and page_element.key
                        and page_element.key != root_element.key
                        and page_element.key not in definition.ignore
                    ):
                        section_children[page_element.key] = page_element.to_dict()
                        sections_and_childs_names.append(page_element.key)

                for element in section_children.values():
                    section_file.add_element(element)

                section_file.save()

    return sections, sections_and_childs_names


def analyze_url(
    page_file,
    definition,
    forms_dir=FORMS_DIR,
    sections_dir=SECTIONS_DIR,
    render=False,
):
    """Download and analyze the target URL into forms, sections, and page elements."""
    logger.info("Starting analysis of URL: %s", page_file.url)
    soup = fetch_page_content(page_file.url, render=render)

    forms, forms_ids = process_forms(soup, forms_dir=forms_dir)
    for form in forms:
        page_file.add_form(form.form_name)
    logger.info("Found %d form(s).", len(forms))

    sections, sections_and_childs_names = process_sections(
        soup, definition, sections_dir=sections_dir
    )
    if sections:
        page_file.sections = sections
    logger.info("Processed %d section(s).", len(sections))

    all_elements = extract_elements(soup)
    page_file.elements = process_all_elements_flat(
        all_elements, definition, forms_ids, sections_and_childs_names
    )
    page_file.elements_hierarchical = process_all_elements_hierarchical(
        all_elements, forms_ids, sections_and_childs_names
    )
    logger.info("URL analysis completed.")


def main(args):
    logger.info("Analyzing page '%s'.", args.page_name)

    definition = DefinitionFile(args.page_name)
    definition.load()
    if args.page_name:
        definition.page_name = args.page_name
    if args.url:
        definition.url = args.url
    definition.save()

    page_file = PageFile(definition.page_name, directory=str(PAGES_DIR))
    page_file.load()

    if not definition.url:
        logger.error("URL and page_name are required for a new page definition.")
        sys.exit(1)
    page_file.url = definition.url

    analyze_url(page_file, definition, render=getattr(args, "render", False))
    page_file.save()
    page_file.save_hierarchical()
    logger.info("Saved page YAML artifacts to %s.", PAGES_DIR)


def build_parser():
    parser = argparse.ArgumentParser(
        description="Analyze a web page and export identifiable elements to YAML."
    )
    parser.add_argument("page_name", type=str, help="Logical page name")
    parser.add_argument(
        "--url",
        type=str,
        required=False,
        help="Target page URL (required when creating a new page definition)",
    )
    parser.add_argument(
        "--render",
        action="store_true",
        help="Render JavaScript in a headless browser (Playwright or Selenium) for SPA pages",
    )
    return parser


if __name__ == "__main__":
    main(build_parser().parse_args())
