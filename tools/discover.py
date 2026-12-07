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

import argparse
import logging
import sys
from pathlib import Path
from urllib.parse import urljoin

import requests
from bs4 import BeautifulSoup

TOOLS_ROOT = Path(__file__).resolve().parent
if str(TOOLS_ROOT) not in sys.path:
    sys.path.insert(0, str(TOOLS_ROOT))

from src.classes.definition_file import DefinitionFile

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def fetch_page_content(url):
    try:
        response = requests.get(url, timeout=30)
        response.raise_for_status()
        return BeautifulSoup(response.text, "html.parser")
    except requests.RequestException as e:
        logger.error("Failed to fetch %s: %s", url, e)
        return None


def find_links_with_attributes(soup):
    links_with_attributes = {}
    tags = (
        soup.find_all("a", {"data-test-id": True})
        + soup.find_all("a", {"id": True})
        + soup.find_all("a", {"name": True})
    )
    for tag in tags:
        key = tag.get("data-test-id") or tag.get("id") or tag.get("name")
        href = tag.get("href")
        if key and href and key not in links_with_attributes:
            links_with_attributes[key] = href
    return links_with_attributes


def recursive_discover(name, base_url, relative_url=None, visited_urls=None):
    if visited_urls is None:
        visited_urls = set()

    url = urljoin(base_url, relative_url) if relative_url else base_url
    url = url.split("#")[0]
    if url in visited_urls:
        logger.info("URL already visited: %s, skipping.", url)
        return
    visited_urls.add(url)

    definition = DefinitionFile(name)
    definition.load()
    definition.url = url
    definition.save()

    soup = fetch_page_content(url)
    if soup is None:
        return

    links = find_links_with_attributes(soup)
    if not links:
        logger.info("No identifiable links found on %s", url)
        return

    logger.info("Discovered %d identifiable link(s) on %s", len(links), url)
    for key, link_url in links.items():
        next_name = "_".join(filter(None, url.split("/")[3:])) or key
        recursive_discover(next_name, base_url, link_url, visited_urls)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="Recursively discover identifiable links and create page definitions."
    )
    parser.add_argument("name", type=str, help="Initial page definition name")
    parser.add_argument("url", type=str, help="Starting URL to crawl")
    cli_args = parser.parse_args()
    recursive_discover(cli_args.name, cli_args.url)
