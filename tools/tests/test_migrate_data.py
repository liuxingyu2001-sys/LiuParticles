import importlib.util
import sqlite3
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
            (old / "config.yml").write_text(config)
            (old / "packs").mkdir()
            (old / "packs/legacy.jar").write_bytes(b"legacy")
            (old / "locale").mkdir()
            (old / "locale/en_US.yml").write_text("prefix: English")
            (old / "preset_groups.yml").write_text("page1:\n  title: 'Load A Preset Group'\n  custom: 保留\n")
            # 打开 WAL 模式，使装备数据仍在日志中，验证备份接口没有漏数据。
            with sqlite3.connect(old / "playerparticles.db") as connection:
                connection.execute("pragma journal_mode=wal")
                connection.execute("create table playerparticles_particle (effect text, style text)")
                connection.execute("insert into playerparticles_particle values ('flame', 'wings')")
                connection.commit()
                migration.migrate(old, new)
                with sqlite3.connect(new / "liuparticles.db") as migrated:
                    self.assertEqual([("flame", "wings")], migrated.execute("select * from playerparticles_particle").fetchall())
                migrated.close()
            connection.close()
            self.assertEqual(config, (old / "config.yml").read_text())
            self.assertIn("database-name: shared", (new / "config.yml").read_text())
            self.assertIn("locale: zh_CN", (new / "config.yml").read_text())
            self.assertIn("流光粒子", (new / "locale/zh_CN.yml").read_text())
            self.assertIn("custom: 保留", (new / "preset_groups.yml").read_text())
            self.assertIn("选择预设粒子组", (new / "preset_groups.yml").read_text())
            self.assertFalse((new / "packs").exists())
            self.assertFalse((new / "playerparticles.db").exists())

    def test_existing_target_is_never_overwritten(self):
        with tempfile.TemporaryDirectory() as temp:
            old, new = Path(temp) / "old", Path(temp) / "new"
            old.mkdir()
            new.mkdir()
            (old / "config.yml").write_text("locale: en_US")
            marker = new / "keep.txt"
            marker.write_text("原有数据")
            with self.assertRaises(ValueError):
                migration.migrate(old, new)
            self.assertEqual("原有数据", marker.read_text())

    def test_target_cannot_be_inside_source(self):
        with tempfile.TemporaryDirectory() as temp:
            old = Path(temp)
            (old / "config.yml").write_text("locale: en_US")
            with self.assertRaises(ValueError):
                migration.migrate(old, old / "new")
