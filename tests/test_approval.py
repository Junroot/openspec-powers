import re
import tempfile
import unittest
from datetime import datetime, timezone
from pathlib import Path

from osp.approval import approval_status, hashed_files, write_approval

NOW = datetime(2026, 12, 12, 10, 0, 0, tzinfo=timezone.utc)


class ApprovalTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.change = Path(self._tmp.name) / "add-cache"
        self.record = Path(self._tmp.name) / ".openspec-powers" / "approvals" / "add-cache.md"
        nested = self.change / "specs" / "identity" / "user-auth"
        nested.mkdir(parents=True)
        (self.change / "design.md").write_text("# Design\n", encoding="utf-8")
        (self.change / "proposal.md").write_text("# Proposal\n", encoding="utf-8")
        (nested / "spec.md").write_text("# Spec\n", encoding="utf-8")

    def tearDown(self):
        self._tmp.cleanup()

    def test_missing_when_no_file(self):
        self.assertEqual(approval_status(self.change, self.record).state, "missing")

    def test_fresh_after_write_includes_nested_specs(self):
        path = write_approval(self.change, self.record, 1, NOW)
        self.assertEqual(path, self.record)
        self.assertIn("specs/identity/user-auth/spec.md", path.read_text(encoding="utf-8"))
        self.assertEqual(hashed_files(self.change), ["design.md", "specs/identity/user-auth/spec.md"])
        status = approval_status(self.change, self.record)
        self.assertEqual((status.state, status.changed), ("fresh", []))

    def test_proposal_edit_does_not_stale(self):
        write_approval(self.change, self.record, 1, NOW)
        (self.change / "proposal.md").write_text("# Proposal\n\nEdited.\n", encoding="utf-8")
        self.assertEqual(approval_status(self.change, self.record).state, "fresh")

    def test_stale_when_design_edited(self):
        write_approval(self.change, self.record, 1, NOW)
        (self.change / "design.md").write_text("# Design\n\nChanged.\n", encoding="utf-8")
        status = approval_status(self.change, self.record)
        self.assertEqual((status.state, status.changed), ("stale", ["design.md"]))

    def test_stale_when_spec_added_after_approval(self):
        write_approval(self.change, self.record, 1, NOW)
        billing = self.change / "specs" / "billing"
        billing.mkdir()
        (billing / "spec.md").write_text("# Spec\n", encoding="utf-8")
        status = approval_status(self.change, self.record)
        self.assertEqual((status.state, status.changed), ("stale", ["specs/billing/spec.md"]))

    def test_stale_when_spec_removed(self):
        write_approval(self.change, self.record, 1, NOW)
        (self.change / "specs" / "identity" / "user-auth" / "spec.md").unlink()
        status = approval_status(self.change, self.record)
        self.assertEqual((status.state, status.changed), ("stale", ["specs/identity/user-auth/spec.md"]))

    def test_non_pass_verdict_is_missing(self):
        path = write_approval(self.change, self.record, 1, NOW)
        path.write_text(path.read_text(encoding="utf-8").replace("verdict: PASS", "verdict: FAIL"), encoding="utf-8")
        self.assertEqual(approval_status(self.change, self.record).state, "missing")

    def test_unparseable_file_is_missing(self):
        self.record.parent.mkdir(parents=True)
        self.record.write_text("approved, trust me\n", encoding="utf-8")
        self.assertEqual(approval_status(self.change, self.record).state, "missing")

    def test_written_format(self):
        text = write_approval(self.change, self.record, 2, NOW).read_text(encoding="utf-8")
        self.assertIn("- verdict: PASS", text)
        self.assertIn("- review_rounds: 2", text)
        self.assertIn("- approved_at: 2026-12-12T10:00:00Z", text)
        hash_lines = [l for l in text.split("\n") if "sha256:" in l]
        self.assertEqual(len(hash_lines), 2)
        for line in hash_lines:
            self.assertRegex(line, r"^- \S+ sha256:[0-9a-f]{64}$")

    def test_hash_is_sha256_of_raw_bytes(self):
        (self.change / "design.md").write_bytes(b"# Design\r\n")
        text = write_approval(self.change, self.record, 1, NOW).read_text(encoding="utf-8")
        # sha256(b"# Design\r\n"), computed independently with `printf '# Design\r\n' | shasum -a 256`
        self.assertRegex(text, r"- design\.md sha256:%s" % EXPECTED_CRLF_HASH)


EXPECTED_CRLF_HASH = "856a0534e3bdc79f0ddd49805422f8994a660237f06376b8793142c0341f1549"


if __name__ == "__main__":
    unittest.main()
