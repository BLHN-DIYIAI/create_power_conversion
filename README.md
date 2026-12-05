# Create 电能转化 (Create Power Bridge)

一个给 **Minecraft 1.21.1 + NeoForge** 的桥梁模组：把 **Create: Electro Energetics** 的电网与 **FE**（Forge Energy / NeoForge Energy）双向互转。

## 依赖

| 模组 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.230+ |
| Create | 6.0.10+ |
| Create: Electro Energetics | 1.21.1-1.1.4+ |
| Jade（可选） | 11+ （装了会显示机器状态） |

## 内容

单方块机器「电力转化机」，七个等级，每一级决定电压与功率上限：

| 等级 | 输出电压 | 最大功率 | 缓冲 |
|---|---|---|---|
| 铜 | 500 V | 1,024 FE/t | 1,000,000 FE |
| 铁 | 800 V | 2,048 FE/t | 1,000,000 FE |
| 金 | 1,200 V | 4,096 FE/t | 1,000,000 FE |
| 绿宝石 | 2,000 V | 8,192 FE/t | 1,000,000 FE |
| 钻石 | 3,500 V | 16,384 FE/t | 1,000,000 FE |
| 下界合金 | 6,000 V | 32,768 FE/t | 1,000,000 FE |
| 下界之星 | 10,000 V | 65,536 FE/t | 1,000,000 FE |

### 六面布局

```
        顶：散热片
   ┌──────────────────┐
左 │ 正极(+)    负极(−)│ 右
   │     操作面板      │ 正面
   └──────────────────┘
        背面：FE 接口
```

- **正面**：右击打开面板（停止 / 方向切换 / 电压 / 缓冲）
- **背面**：FE 输入输出
- **左面**：CEE 正极接线端
- **右面**：CEE 负极接线端

### 两种模式

- **EE → FE**：正负极之间有电压时，按 `电压 / 核心电压 × 满功率` 充入缓冲
- **FE → EE**：缓冲有电时，正负极之间提供该等级的电压；空载不耗电

扳手右击可切换方向，屏幕下方会提示。

## 从源码构建

```bash
git clone <你的仓库地址>
cd create_power_conversion
```

### 1. 放依赖 jar

本工程用 `libs/` 下的本地 jar 编译（保证与目标整合包版本一致），仓库里不含这些文件。把它们下载后放进 `libs/`：

| 文件 | 来源 |
|---|---|
| `create-1.21.1-6.0.10.jar` | CurseForge / Modrinth（Create 6.0.10 for 1.21.1） |
| `electroenergetics-1.21.1-1.1.4.jar` | CurseForge / Modrinth（Create: Electro Energetics） |
| `flywheel-neoforge-1.21.1-1.0.6.jar` | Create 的前置 |
| `ponder-neoforge-1.0.82+mc1.21.1.jar` | Create 的前置 |
| `Registrate-MC1.21-1.3.0+67.jar` | Create 的前置 |
| `Jade-1.21.1-NeoForge-*.jar` | 可选，仅用于编译 Jade 集成 |

### 2. 构建

```bash
./gradlew build
```

产物在 `build/libs/create_power_conversion-<版本>.jar`。

开发环境下跑客户端如果遇到 LWJGL 原生库报错，可以设置环境变量指向已解包的 natives 目录：

```bash
export LWJGL_NATIVES_DIR=/path/to/natives   # Windows: set LWJGL_NATIVES_DIR=D:\path\to\natives
```

## 安装

1. 装好 NeoForge 1.21.1 + Create 6 + Electro Energetics
2. 把 `create_power_conversion-x.y.z.jar` 放进 `mods/`
3. 启动即可，物品在「Create 电能转化」创造标签页

## 免责声明

本模组是**非官方**附属模组，与 Create、Create: Electro Energetics 的开发团队没有任何隶属或合作关系。

- 未使用 Create 或 Electro Energetics 的任何美术资源（贴图、模型、音效均由本项目自行绘制）
- 未打包上述模组的代码，仅在运行时通过公开 API 交互
- 模组名称中的「Create」仅用于说明所适配的生态，「电能转化」为本项目自有名称

## 许可

MIT
