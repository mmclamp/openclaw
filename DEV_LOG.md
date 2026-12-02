# OpenClaw App 开发记录

> 本仓库 fork 自 `openclaw/openclaw`，用于 OpenClaw Android App 的定制开发与打包。
> 每次修改均通过 Git commit 留痕，并在本文件追加记录。

## 三层同步链路（约定）

```
源仓库 upstream  ──追踪──▶  远程 fork origin  ──追踪──▶  本地 local
openclaw/openclaw          mmclamp/openclaw             本机工作副本
```

**核心原则**：本地不保留独立的临时改动分支；每次开发都从上游最新代码 rebase 起步，在最新基础上修改。

- **upstream**（源仓库）：`https://github.com/openclaw/openclaw.git`
- **origin**（远程 fork）：`https://github.com/mmclamp/openclaw.git`
- **本地 main**：追踪 `origin/main`

### 每次修改的标准流程

```bash
# 1. 同步上游源仓库最新代码到本地
git fetch upstream main

# 2. rebase 到上游最新（在本地最新基础上开发）
git rebase upstream/main

# 3. 修改代码 → 提交留痕
git add . && git commit -m "feat: 具体改动说明"

# 4. 同步到远程 fork
git push origin main
```

> 如遇冲突：解决后 `git add . && git rebase --continue`；放弃则 `git rebase --abort`。

## 环境与账号

- GitHub 账号：`mmclamp`
- 打包环境：Node 24、JDK 21、Android SDK（platform/build-tools 37）、Gradle 9.8.2
- 沙箱网络绕行：Maven/npm 走国内镜像；libsodium 走本地仓库；API 37 platform 手动补元数据（仅打包时需要，不提交到源码）

---

## 记录

### 2026-12-02 · 重置为干净链路，本地丢弃临时改动

**背景**：先前为在沙箱打包做过构建配置改动（镜像/Gradle 路径），并 rebase 到上游。现按新约定重建链路。

**本次操作**：
- 远程 fork `mmclamp/openclaw` 已建立（parent: `openclaw/openclaw`），本地 `origin` 指向它，`upstream` 指向源仓库
- 本地 `main` 追踪 `origin/main`
- 本地重置到上游最新 `43ba2666b`，**丢弃**此前的打包环境临时改动（不污染源码）
- 保留本开发日志作为唯一本地记录

**待办**：
- 远程 fork 尚未同步上游最新（GitHub 网页 fork 的 main 停在 `6ccd46982`）；需在 GitHub 网页点 "Sync fork" 或待 Git 通道恢复后用 `git push origin main` 同步
- 等待具体开发需求（App 配置项 / 界面功能）

**已知问题**：GitHub Git 通道（`github.com/...git`）此前持续 502，`push`/`fetch origin` 失败；API 可用但 integration token 无 contents 写权限。Git 通道恢复后按上方流程同步。

---

### 2026-12-02 · Gateway 列表新增编辑功能

**需求**：Gateway 列表每项加"编辑"按钮 → 弹窗改主机/端口/TLS/凭据（留空保留原值）→ 保存后若配置变化则重连。

**实现**（基于上游最新 `43ba2666b` rebase 后开发）：
- `GatewayRegistry.kt`：新增 `replaceConfig(oldStableId, newEntry)` 原子方法，处理 host/port/contextPath 变化导致的 stableId 迁移，同步迁移 activeStableId/connectedStableIds，保留 localName/lastConnectedAtMs
- `MainViewModel.kt`：新增 `editGatewayAndReconnect(...)`，迁移凭据到新 stableId（留空=保留旧值）、更新 registry、配置变化时经 `configureGatewayAndConnect` 断开重连
- `SettingsScreens.kt`：GatewaySettingsScreen 列表加 "Edit" 按钮，新增 `FoldAwarePrompt` 编辑弹窗（预填 host/port/TLS，凭据留空），保存走 `editGatewayAndReconnect`
- `GatewayRegistryStoreTest.kt`：新增 `replaceConfigMigratesIdentityStateAndPreservesUserMetadata` 测试

**验证**：
- `:app:compileThirdPartyDebugKotlin` BUILD SUCCESSFUL
- `GatewayRegistryStoreTest` 全部通过（Robolectric 离线 jar 已缓存到 ~/.m2/repository）

> ⚠️ 关键设计：host/port/contextPath 改变会改变 stableId，凭据按 stableId 存储，故编辑时先迁移凭据再重连，避免丢失认证信息。

---

（后续开发记录在此追加）
