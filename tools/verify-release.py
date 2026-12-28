#!/usr/bin/env python3
"""检查最终发行包的插件身份、API 隔离、中文资源与授权文件。"""
import re
import sys
from pathlib import Path
from zipfile import ZipFile


def verify(jar):
    root = Path(__file__).resolve().parents[1]
    with ZipFile(jar) as archive:
        names = archive.namelist()
        assert len(names) == len(set(names)), "发行包包含重复条目"
        assert not any(n.startswith("dev/esophose/playerparticles/") for n in names), "遗留旧类路径"
        assert not any(n.endswith("PlayerParticlesAPI.class") for n in names), "遗留旧 API"
        assert "cn/liuxingyu/liuparticles/LiuParticles.class" in names
        assert "META-INF/LICENSE" in names, "缺少原授权文件"
        plugin = archive.read("plugin.yml").decode()
        assert "name: LiuParticles" in plugin.splitlines()
        assert "provides:" not in plugin and "@version@" not in plugin
        chinese = archive.read("locale/zh_CN.yml")
        assert chinese == archive.read("locale/en_US.yml"), "默认回退语言不是中文"
        assert chinese == (root / "src/main/resources/locale/zh_CN.yml").read_bytes(), "语言资源未重新打包"
        # 检查每个内置效果和样式都有中文名称，避免只翻译示例项目。
        properties = archive.read("particle_names_zh_CN.properties").decode()
        translations = dict(line.split("=", 1) for line in properties.splitlines()
                            if line and not line.startswith("#"))
        source = root / "src/main/java/cn/liuxingyu/liuparticles"
        effects = re.findall(r"^    ([A-Z][A-Z_]+)\(", (source / "particles/ParticleEffect.java").read_text(encoding="utf-8"), re.M)
        styles = []
        for file in (source / "styles").glob("ParticleStyle*.java"):
            styles.extend(re.findall(r'super\("([^\"]+)"', file.read_text(encoding="utf-8")))
        for kind, identifiers in [("effect", [e.lower() for e in effects]), ("style", styles)]:
            for name in identifiers:
                assert re.search(r"[\u4e00-\u9fff]", translations[kind + "." + name]), name
        print("发行包检查通过：旧标识/API 已移除，中文资源完整，原授权已保留。")
        print(f"中文粒子类型 {len(effects)} 种，样式 {len(styles)} 种。")


if __name__ == "__main__":
    verify(sys.argv[1])
