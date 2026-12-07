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

"""Unified CLI entrypoint (`framework-auto-tools`) for page analysis and test generation."""

import argparse
import sys
from pathlib import Path

TOOLS_ROOT = Path(__file__).resolve().parent.parent
if str(TOOLS_ROOT) not in sys.path:
    sys.path.insert(0, str(TOOLS_ROOT))

import analyzer
import discover
import generate_locators
import generate_tests
from src.paths import FEATURES_DIR, FORMS_DIR, LOCATORS_FILE, PAGES_DIR, SECTIONS_DIR, URIS_FILE


def build_parser():
    """Construct the top-level argparse CLI with analyze, locators, generate, and discover subcommands."""
    parser = argparse.ArgumentParser(
        prog="framework-auto-tools",
        description="Unified page analyzer, locator generator, and Cucumber feature generator.",
    )
    subparsers = parser.add_subparsers(dest="command", required=True)

    p_analyze = subparsers.add_parser("analyze", help="Analyze a page URL into YAML artifacts")
    p_analyze.add_argument("page_name", type=str, help="Logical page name")
    p_analyze.add_argument("--url", type=str, required=False, help="Target page URL")
    p_analyze.add_argument(
        "--render",
        action="store_true",
        help="Render JavaScript in a headless browser for SPA pages",
    )

    p_locators = subparsers.add_parser("locators", help="Update locators.properties from YAML artifacts")
    p_locators.add_argument("--pages-dir", default=str(PAGES_DIR))
    p_locators.add_argument("--sections-dir", default=str(SECTIONS_DIR))
    p_locators.add_argument("--forms-dir", default=str(FORMS_DIR))
    p_locators.add_argument("--locators-file", default=str(LOCATORS_FILE))

    p_gen = subparsers.add_parser("generate", help="Generate a Cucumber .feature file for an analyzed page")
    p_gen.add_argument("page_name", type=str, help="Logical page name")
    p_gen.add_argument("--pages-dir", default=str(PAGES_DIR))
    p_gen.add_argument("--sections-dir", default=str(SECTIONS_DIR))
    p_gen.add_argument("--forms-dir", default=str(FORMS_DIR))
    p_gen.add_argument("--features-dir", default=str(FEATURES_DIR))
    p_gen.add_argument("--uris-file", default=str(URIS_FILE))
    p_gen.add_argument("--use-placeholders", action="store_true")
    p_gen.add_argument("--safe-dir", action="store_true")
    p_gen.add_argument("--dry-run", action="store_true")

    p_discover = subparsers.add_parser("discover", help="Recursively discover identifiable links")
    p_discover.add_argument("name", type=str, help="Initial definition name")
    p_discover.add_argument("url", type=str, help="Starting URL to crawl")

    return parser


def main(argv=None):
    """Dispatch CLI subcommands."""
    args = build_parser().parse_args(argv)
    if args.command == "analyze":
        analyzer.main(args)
    elif args.command == "locators":
        generate_locators.main(
            pages_dir=args.pages_dir,
            sections_dir=args.sections_dir,
            locators_file=args.locators_file,
            forms_dir=args.forms_dir,
        )
    elif args.command == "generate":
        generate_tests.main(
            args.page_name,
            pages_dir=args.pages_dir,
            sections_dir=args.sections_dir,
            features_dir=args.features_dir,
            forms_dir=args.forms_dir,
            dry_run=args.dry_run,
            use_placeholders=args.use_placeholders,
            uris_file=args.uris_file,
            safe_dir=args.safe_dir,
        )
    elif args.command == "discover":
        discover.recursive_discover(args.name, args.url)


if __name__ == "__main__":
    main()
