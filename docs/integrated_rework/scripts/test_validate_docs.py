"""Regression checks for current-source validation; no root mirrors are created."""
import importlib.util
from pathlib import Path
from contextlib import contextmanager
import uuid
@contextmanager
def fixture():
    directory = Path(__file__).resolve().parents[3] / 'build' / 'validator-fixtures' / uuid.uuid4().hex
    directory.mkdir(parents=True)
    yield str(directory)
import unittest

spec = importlib.util.spec_from_file_location("validator", Path(__file__).with_name("validate_docs.py"))
validator = importlib.util.module_from_spec(spec)
spec.loader.exec_module(validator)

class DocumentationValidationTests(unittest.TestCase):
    def test_sync_mutation_option_removed(self):
        self.assertFalse(hasattr(validator, "sync_and_verify_root"))
        self.assertNotIn("--sync", Path(validator.__file__).read_text(encoding="utf-8-sig"))
    def test_missing_canonical_documents_fail(self):
        with fixture() as directory:
            errors=[]
            validator.check_links_and_p0(Path(directory),errors)
            self.assertEqual(16,len(errors))
            self.assertTrue(all(error.startswith("[FILE]") for error in errors))
    def test_schema_missing_is_error(self):
        with fixture() as directory:
            errors=[]
            validator.check_schemas(Path(directory),errors)
            self.assertEqual(len(validator.EXPECTED_SCHEMAS),len(errors))
    def test_broken_link_and_late_header(self):
        with fixture() as directory:
            source=Path(directory)
            for name in validator.EXPECTED_MD_FILES:
                (source/name).write_text("\n"*30 + "Design Status: REVIEW\n---\n[bad](absent.md)",encoding="utf-8")
            errors=[]
            validator.check_links_and_p0(source,errors)
            self.assertEqual(16,sum(error.startswith("[LINK]") for error in errors))
            self.assertFalse(any(error.startswith("[A-07]") for error in errors))

if __name__ == "__main__":
    unittest.main()

