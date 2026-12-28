#!/usr/bin/env python3
"""停服后复制旧数据到新目录，保留原目录；不会覆盖已有目标。"""
import argparse
import re
import shutil
import sqlite3
import tempfile
from contextlib import closing
from pathlib import Path


def migrate(source, target):
    source, target = Path(source).resolve(), Path(target).resolve()
    if not (source / "config.yml").is_file():
        raise ValueError("源目录中没有 config.yml")
    if target.exists() or source == target or source in target.parents:
        raise ValueError("目标必须是源目录之外尚不存在的新目录")
    resources = Path(__file__).resolve().parents[1] / "src/main/resources"
    if not (resources / "locale/zh_CN.yml").is_file():
        raise ValueError("请在完整源码目录内运行此工具")
    target.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix=".liuparticles-migrate-", dir=target.parent) as temp:
        staging = Path(temp) / "data"
        shutil.copytree(source, staging, ignore=shutil.ignore_patterns(
            "locale", "packs", "playerparticles.db", "playerparticles.db-wal",
            "playerparticles.db-shm", "playerparticles.db-journal"))
        # 使用 SQLite 备份接口，连同已提交的 WAL 数据一起复制。
        database = source / "playerparticles.db"
        if database.exists():
            with closing(sqlite3.connect(database.as_uri() + "?mode=ro", uri=True)) as old:
                with closing(sqlite3.connect(staging / "liuparticles.db")) as new:
                    old.backup(new)
        shutil.copytree(resources / "locale", staging / "locale")
        config = staging / "config.yml"
        text = config.read_text(encoding="utf-8")
        if re.search(r"^locale:", text, re.M):
            text = re.sub(r"^locale:.*$", "locale: zh_CN", text, flags=re.M)
        else:
            text += "\nlocale: zh_CN\n"
        config.write_text(text, encoding="utf-8")
        # 翻译原版预设的默认显示文字，保留用户自定义预设和参数。
        presets = staging / "preset_groups.yml"
        if presets.exists():
            text = presets.read_text(encoding="utf-8")
            defaults = {"Load A Preset Group": "选择预设粒子组", "Raincloud": "雨云",
                        "Rainbows": "彩虹", "Angel": "天使"}
            for original, chinese in defaults.items():
                text = re.sub(r"(?m)^(\s*(?:title|display-name):\s*)['\"]?"
                              + re.escape(original) + r"['\"]?\s*$",
                              lambda match: match[1] + "'" + chinese + "'", text)
            presets.write_text(text, encoding="utf-8")
        staging.rename(target)
    return target


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", help="旧 PlayerParticles 数据目录")
    parser.add_argument("target", help="尚不存在的 LiuParticles 数据目录")
    args = parser.parse_args()
    try:
        print("迁移完成，原目录已保留：", migrate(args.source, args.target))
    except (ValueError, OSError, sqlite3.Error) as error:
        parser.exit(1, "迁移失败：" + str(error) + "\n")
