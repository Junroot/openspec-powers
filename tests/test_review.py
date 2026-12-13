import tempfile
import unittest
from pathlib import Path

from osp.approval import current_hashes, hashed_files
from osp.review import MAX_REVIEWS, ReviewLimit, latest_review, review_covers, start_review


class ReviewTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        root = Path(self._tmp.name).resolve()
        self.change = root / "openspec" / "changes" / "c"
        (self.change / "specs" / "a").mkdir(parents=True)
        (self.change / "design.md").write_text("# Design\n", encoding="utf-8")
        (self.change / "specs" / "a" / "spec.md").write_text("# Spec\n", encoding="utf-8")
        self.reviews = root / ".openspec-powers" / "reviews" / "c"

    def tearDown(self):
        self._tmp.cleanup()

    def end_with(self, path, last_lines):
        with open(path, "a", encoding="utf-8") as f:
            f.write(last_lines)

    def blocked(self, path):
        self.end_with(path, "1. [High] design.md: a finding\n\nVerdict: blocked (1 findings)\n")

    def test_start_review_numbers_rounds_and_stamps_hashes(self):
        first = start_review(self.change, self.reviews)
        self.assertEqual(first.name, "round-1.md")
        self.blocked(first)
        self.assertEqual(start_review(self.change, self.reviews).name, "round-2.md")
        text = first.read_text(encoding="utf-8")
        self.assertTrue(text.startswith("# Design Review: round 1\n"))
        self.assertIn("## Reviewed", text)
        self.assertIn("## Findings", text)
        hash_lines = [line for line in text.split("\n") if "sha256:" in line]
        self.assertEqual(len(hash_lines), len(hashed_files(self.change)))
        self.assertEqual(latest_review(self.reviews).hashes, current_hashes(self.change))
        self.assertEqual(latest_review(self.reviews).round, 2)

    def test_start_review_keeps_a_copy_of_the_reviewed_files(self):
        self.blocked(start_review(self.change, self.reviews))
        copy = self.reviews / "round-1.reviewed"
        self.assertEqual((copy / "design.md").read_text(encoding="utf-8"), "# Design\n")
        self.assertEqual((copy / "specs" / "a" / "spec.md").read_text(encoding="utf-8"), "# Spec\n")
        (self.change / "design.md").write_text("# Design\n\nEdited.\n", encoding="utf-8")
        self.assertEqual((copy / "design.md").read_text(encoding="utf-8"), "# Design\n")
        start_review(self.change, self.reviews)
        self.assertIn("Edited.", (self.reviews / "round-2.reviewed" / "design.md").read_text(encoding="utf-8"))
        start_review(self.change, self.reviews, new=True)
        self.assertFalse((self.reviews / "round-2.reviewed").exists())
        self.assertIn("Edited.", (self.reviews / "round-1.reviewed" / "design.md").read_text(encoding="utf-8"))

    def test_start_review_reuses_a_round_nobody_reviewed(self):
        first = start_review(self.change, self.reviews)
        (self.change / "design.md").write_text("# Design\n\nEdited.\n", encoding="utf-8")
        again = start_review(self.change, self.reviews)
        self.assertEqual(again, first)
        self.assertFalse((self.reviews / "round-2.md").exists())
        self.assertEqual(latest_review(self.reviews).hashes, current_hashes(self.change))
        self.assertIn("Edited.", (self.reviews / "round-1.reviewed" / "design.md").read_text(encoding="utf-8"))
        self.blocked(again)
        self.assertEqual(start_review(self.change, self.reviews).name, "round-2.md")
        self.assertEqual(start_review(self.change, self.reviews).name, "round-2.md")

    def test_review_start_refuses_a_fourth_round(self):
        for _ in range(MAX_REVIEWS):
            self.blocked(start_review(self.change, self.reviews))
        with self.assertRaises(ReviewLimit):
            start_review(self.change, self.reviews)
        self.assertEqual(start_review(self.change, self.reviews, new=True).name, "round-1.md")
        self.assertFalse((self.reviews / "round-2.md").exists())
        self.assertFalse((self.reviews / "round-3.md").exists())

    def test_latest_review_reads_the_last_line_verdict(self):
        cases = [
            ("Verdict: pass\n", "pass"),
            ("Verdict: blocked (2 findings)\n", "blocked"),
            ("Verdict: pass — all paths covered\n", "pass"),
            ("verdict pass\n", None),
            ("Verdict: pass\n\n\n", "pass"),
            ("Verdict: pass\nmore text after\n", None),
        ]
        for tail, expected in cases:
            with self.subTest(tail=tail):
                path = start_review(self.change, self.reviews, new=True)
                self.end_with(path, tail)
                self.assertEqual(latest_review(self.reviews).verdict, expected)
        self.blocked(start_review(self.change, self.reviews, new=True))
        second = start_review(self.change, self.reviews)
        self.assertEqual(latest_review(self.reviews).path, second)
        self.assertEqual(latest_review(self.reviews).round, 2)

    def test_latest_review_none_without_rounds(self):
        self.assertIsNone(latest_review(self.reviews))
        self.reviews.mkdir(parents=True)
        self.assertIsNone(latest_review(self.reviews))

    def test_latest_review_orders_rounds_numerically(self):
        self.reviews.mkdir(parents=True)
        for n in (2, 10):
            (self.reviews / ("round-%d.md" % n)).write_text("# Design Review: round %d\n" % n, encoding="utf-8")
        self.assertEqual(latest_review(self.reviews).round, 10)

    def test_review_covers_only_the_files_it_saw(self):
        start_review(self.change, self.reviews)
        self.assertTrue(review_covers(self.change, latest_review(self.reviews)))
        (self.change / "design.md").write_text("# Design\n\nEdited.\n", encoding="utf-8")
        self.assertFalse(review_covers(self.change, latest_review(self.reviews)))
        start_review(self.change, self.reviews)
        self.assertTrue(review_covers(self.change, latest_review(self.reviews)))
        (self.change / "specs" / "b").mkdir()
        (self.change / "specs" / "b" / "spec.md").write_text("# Spec\n", encoding="utf-8")
        self.assertFalse(review_covers(self.change, latest_review(self.reviews)))


if __name__ == "__main__":
    unittest.main()
