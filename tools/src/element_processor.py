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

"""Flat and hierarchical BeautifulSoup element processing routines."""

from src.classes.page_element import PageElement
from src.element_utils import is_top_level_element, is_top_level_element_hierarchy


def process_element_flat(element, ignore_criteria=None):
    """Convert a BeautifulSoup element into a PageElement unless excluded by ignore_criteria."""
    criteria = ignore_criteria or {}
    page_element = PageElement.create_from_soup_element(element)
    if (
        page_element.type is None
        or page_element.key in criteria.get("sections", [])
        or page_element.key in criteria.get("forms", [])
        or page_element.key in criteria.get("ignore", [])
    ):
        return None
    return page_element


def process_all_elements_flat(all_elements, definition, forms_ids, sections_and_childs_names):
    """Produce a flat key-to-dict map of identifiable elements excluding forms, sections, and ignored IDs."""
    ignore_criteria = {
        "sections": sections_and_childs_names,
        "forms": forms_ids,
        "ignore": definition.ignore,
    }
    return {
        processed_element.key: processed_element.to_dict()
        for element in all_elements
        if (processed_element := process_element_flat(element, ignore_criteria)) is not None
    }


def should_ignore_element(element, ignore_criteria):
    """Return True if element.key appears in any list inside ignore_criteria."""
    element_name = element.key if element else None
    return any(element_name in ignore_criteria[criteria] for criteria in ignore_criteria)


def process_child_elements(element, known_elements, sections, forms_ids):
    """Recursively collect direct identifiable descendants of element."""
    child_page_elements = []
    for descendant in element.descendants:
        if descendant != element and descendant.name:
            if is_top_level_element_hierarchy(descendant, element):
                child_page_element = process_element_hierarchy(
                    descendant, known_elements, sections, forms_ids
                )
                if child_page_element:
                    child_page_elements.append(child_page_element)
    return child_page_elements


def process_element_hierarchy(element, known_elements, sections, forms_ids):
    """Build a hierarchical PageElement tree rooted at element."""
    page_element = PageElement.create_from_soup_element(element)
    if should_ignore_element_hierarchical(page_element, known_elements, sections, forms_ids):
        return None

    known_elements.add(page_element.key)
    child_page_elements = process_child_elements(element, known_elements, sections, forms_ids)
    if child_page_elements:
        page_element.elements = child_page_elements
    return page_element


def should_ignore_element_hierarchical(page_element, known_elements, sections, forms_ids):
    """Return True if page_element lacks a key, was already visited, or belongs to a section/form."""
    return (
        page_element.key is None
        or page_element.key in known_elements
        or page_element.key in sections
        or page_element.key in forms_ids
    )


def process_all_elements_hierarchical(all_elements, forms_ids, sections):
    """Build a nested dictionary of top-level identifiable elements and their descendants."""
    hierarchical_elements = {}
    known_elements = set()
    for element in all_elements:
        if is_top_level_element(element):
            page_element = process_element_hierarchy(element, known_elements, sections, forms_ids)
            if page_element:
                hierarchical_elements[page_element.key] = page_element.to_dict()
    return hierarchical_elements
