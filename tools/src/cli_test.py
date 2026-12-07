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
from unittest.mock import patch

from src import cli


class TestUnifiedCli(unittest.TestCase):
    def test_parses_analyze_with_render_flag(self):
        args = cli.build_parser().parse_args(
            ["analyze", "pricing", "--url", "https://example.com/pricing", "--render"]
        )
        self.assertEqual(args.command, "analyze")
        self.assertEqual(args.page_name, "pricing")
        self.assertEqual(args.url, "https://example.com/pricing")
        self.assertTrue(args.render)

    def test_parses_generate_with_safe_dir_placeholders_and_dry_run(self):
        args = cli.build_parser().parse_args(
            ["generate", "home", "--use-placeholders", "--safe-dir", "--dry-run"]
        )
        self.assertEqual(args.command, "generate")
        self.assertEqual(args.page_name, "home")
        self.assertTrue(args.use_placeholders)
        self.assertTrue(args.safe_dir)
        self.assertTrue(args.dry_run)

    def test_dispatches_locators_subcommand(self):
        with patch.object(cli.generate_locators, "main") as mock_loc:
            cli.main(["locators", "--pages-dir", "/tmp/p", "--forms-dir", "/tmp/f"])
            mock_loc.assert_called_once()
            _, kwargs = mock_loc.call_args
            self.assertEqual(kwargs["pages_dir"], "/tmp/p")
            self.assertEqual(kwargs["forms_dir"], "/tmp/f")


if __name__ == "__main__":
    unittest.main()
