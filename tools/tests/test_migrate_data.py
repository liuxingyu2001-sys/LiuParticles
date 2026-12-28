import importlib.util
import sqlite3
from contextlib import closing
import tempfile
import unittest
from pathlib import Path

spec = importlib.util.spec_from_file_location("migration", Path(__file__).parents[1] / "migrate-data.py")
migration = importlib.util.module_from_spec(spec)
spec.loader.exec_module(migration)


class MigrationTest(unittest.TestCase):
    def test_copies_equipment_and_settings_without_touching_original(self):
        with tempfile.TemporaryDirectory() as temp:
            old, new = Path(temp) / "PlayerParticles", Path(temp) / "LiuParticles"
            old.mkdir()
            config = "locale: en_US\nmysql-settings:\n  enabled: true\n  database-name: shared\n"
            (old / "config.yml").write_text(config, encoding="utf-8")
            (old / "packs").mkdir()
            (old / "packs/legacy.jar").write_bytes(b"legacy")
            (old / "locale").mkdir()
            (old / "locale/en_US.yml").write_text("prefix: English", encoding="utf-8")
            (old / "preset_groups.yml").write_text("page1:\n  title: 'Load A Preset Group'\n  custom: 保留\n", encoding="utf-8")
            # 打开 WAL 模式，使装备数据仍在日志中，验证备份接口没有漏数据。
            with closing(sqlite3.connect(old / "playerparticles.db")) as connection:
                connection.execute("pragma journal_mode=wal")
                connection.execute("create table playerparticles_particle (effect text, style text)")
                connection.execute("insert into playerparticles_particle values ('flame', 'wings')")
                connection.commit()
                migration.migrate(old, new)
                with closing(sqlite3.connect(new / "liuparticles.db")) as migrated:
                    self.assertEqual([("flame", "wings")], migrated.execute("select * from playerparticles_particle").fetchall())
            self.assertEqual(config, (old / "config.yml").read_text(encoding="utf-8"))
            self.assertIn("database-name: shared", (new / "config.yml").read_text(encoding="utf-8"))
            self.assertIn("locale: zh_CN", (new / "config.yml").read_text(encoding="utf-8"))
            self.assertIn("流光粒子", (new / "locale/zh_CN.yml").read_text(encoding="utf-8"))
            self.assertIn("custom: 保留", (new / "preset_groups.yml").read_text(encoding="utf-8"))
            self.assertIn("选择预设粒子组", (new / "preset_groups.yml").read_text(encoding="utf-8"))
            self.assertFalse((new / "packs").exists())
            self.assertFalse((new / "playerparticles.db").exists())

    def test_failed_sqlite_backup_leaves_no_staging_or_open_handles(self):
        with tempfile.TemporaryDirectory() as temp:
            old, new = Path(temp) / "old", Path(temp) / "new"
            old.mkdir()
            (old / "config.yml").write_text("locale: en_US", encoding="utf-8")
            db = old / "playerparticles.db"
            db.write_bytes(b"invalid sqlite" * 100)
            with self.assertRaises(sqlite3.DatabaseError):
                migration.migrate(old, new)
            self.assertEqual([old], list(Path(temp).iterdir()))
            db.rename(old / "corrupt.db")

    def test_existing_target_is_never_overwritten(self):
        with tempfile.TemporaryDirectory() as temp:
            old, new = Path(temp) / "old", Path(temp) / "new"
            old.mkdir()
            new.mkdir()
            (old / "config.yml").write_text("locale: en_US", encoding="utf-8")
            marker = new / "keep.txt"
            marker.write_text("原有数据", encoding="utf-8")
            with self.assertRaises(ValueError):
                migration.migrate(old, new)
            self.assertEqual("原有数据", marker.read_text(encoding="utf-8"))

    def test_target_cannot_be_inside_source(self):
        with tempfile.TemporaryDirectory() as temp:
            old = Path(temp)
            (old / "config.yml").write_text("locale: en_US", encoding="utf-8")
            with self.assertRaises(ValueError):
                migration.migrate(old, old / "new")
