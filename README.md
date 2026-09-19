# 流光粒子 LiuParticles

基于 Esophose 的开源 PlayerParticles 8.13 修改的简体中文独立版，版本 8.13.1。

插件标识改为 `LiuParticles`，主类位于 `cn.liuxingyu.liuparticles`。旧版
`dev.esophose.playerparticles.api.PlayerParticlesAPI` 已删除，插件自身通过内部
`ParticleService` 操作粒子，不提供旧 API 兼容入口，也不声明 `provides: PlayerParticles`。
因此 PlayerTitle 按旧插件名探测时不会启用其粒子联动，无法再通过旧 API 清空玩家粒子。
称号本身的其他功能由 PlayerTitle 管理；称号附带的 PlayerParticles 粒子联动不再可用。

## 中文内容

- 默认固定使用简体中文；框架的默认回退消息也为中文。
- 菜单、提示、帮助参数说明、预设名称、配置说明使用中文。
- 内置 125 种粒子类型、38 种样式的中文显示名称，并提供物品与方块名称翻译。
- 保留英文命令关键字和内部标识，也可在类型、样式参数中输入中文显示名。
- 保留 `/pp`、`/ppo`、`playerparticles.*` 权限和 `%playerparticles_...%` 变量。
- 保留 `playerparticles_` 数据表前缀，继续使用原来的 MySQL 数据。
- 自定义显示名称优先保留；旧配置中等于内部英文标识的名称会自动按中文显示。

物品名称来自 Minecraft 简体中文资源；原版代码及授权见 `LICENSE`，原作者署名保留。

## 从 PlayerParticles 更换

1. 完整停止需要更换的子服，备份旧插件和数据库。
2. 从插件加载目录移走旧 `PlayerParticles-*.jar`，安装 `LiuParticles-8.13.1.jar`。
   **不要同时加载两个版本**，否则旧插件仍会被 PlayerTitle 检测，且会争用命令和数据。
3. 在本仓库运行下列迁移命令。工具保留旧目录，拒绝覆盖已存在的新目录：

   ```sh
   python3 tools/migrate-data.py /服务器/plugins/PlayerParticles /服务器/plugins/LiuParticles
   ```

   工具复制原配置（包含 MySQL 设置）、预设及粒子/样式设置，换入新的中文语言包；
   SQLite 数据通过备份接口复制为 `liuparticles.db`。原版二进制扩展包 `packs`
   不会迁移，因为它们依赖已移除的旧类路径，需适配新命名空间后才能使用。
4. 启动各子服，重新装备一次之前已被清除的粒子，再进行 A→B→A 切服验证。
   已被旧插件写入数据库的删除结果不能凭空恢复。

全新安装时不需要迁移，首次启动会生成中文配置。
如手工迁移 SQLite，必须在停服后将旧数据库复制为
`plugins/LiuParticles/liuparticles.db`；MySQL 两服需使用相同连接配置。
不要使用插件管理器热加载来替换版本，完整重启才能清除 PlayerTitle 缓存的旧联动状态。

## 常用命令

```text
/pp                         打开粒子菜单
/pp add 火焰 翅膀           添加火焰翅膀
/pp add flame wings         同样支持英文内部标识
/pp remove 1                卸下编号为 1 的粒子
/pp reset                   卸下全部粒子
/pp group save 我的特效     保存当前粒子组
/pp group load 我的特效     装备已保存的粒子组
/pp reload                  重载配置
```

粒子类型和样式分别使用 `playerparticles.effect.<内部名称>`、
`playerparticles.style.<内部名称>` 权限；通配符分别为
`playerparticles.effect.*`、`playerparticles.style.*`。

## 构建与验证

需要 JDK 25 或更新版本来读取当前 Paper API，插件自身字节码目标仍为 Java 8。

```sh
./gradlew build
python3 tools/verify-release.py build/libs/LiuParticles-8.13.1.jar
python3 -m unittest discover -s tools/tests -v
```

主插件位于 `build/libs/LiuParticles-8.13.1.jar`。本分支不发布旧版 Maven API。
