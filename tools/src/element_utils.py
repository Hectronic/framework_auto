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

"""DOM traversal helpers for identifying top-level and ancestor HTML elements."""

IDENTIFIABLE_ATTRS = ("data-test-id", "id", "name")


def is_top_level_element(element):
    """Return True if element has an identifiable attribute and no identifiable ancestors."""
    for attr in IDENTIFIABLE_ATTRS:
        if element and element.has_attr(attr):
            for ancestor in element.parents:
                if any(a in ancestor.attrs for a in IDENTIFIABLE_ATTRS):
                    return False
            return True
    return False


def get_first_identifiable_ancestor(element):
    """Return the nearest ancestor tag carrying data-test-id, id, or name, or None."""
    for ancestor in element.parents:
        if any(a in ancestor.attrs for a in IDENTIFIABLE_ATTRS):
            return ancestor
    return None


def is_top_level_element_hierarchy(element, parent):
    """Return True if parent is the nearest identifiable ancestor of element."""
    return get_first_identifiable_ancestor(element) == parent


def extract_elements(soup):
    """Return all tags in soup that carry data-test-id, id, or name."""
    return soup.find_all(
        lambda tag: any(tag.has_attr(a) for a in IDENTIFIABLE_ATTRS),
        recursive=True,
    )
