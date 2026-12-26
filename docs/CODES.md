# codes.yml 参考

`codes.yml` 是兑换码定义的唯一来源。数据库只保存领取次数、领取流水和待发奖励，因此备份时请同时备份 `codes.yml` 与数据库。

> GUI 或指令修改兑换码后会重写 `codes.yml`，自定义注释可能丢失。复杂条件分支建议直接编辑 YAML。

## 顶层结构

```yaml
codes:
  PlayerOnce2026:
    enabled: true
    type: PLAYER_LIMIT
    start: "2026-01-01 00:00:00"
    end: "2026-12-31 23:59:59"
```

兑换码 ID **大小写敏感**，支持大写字母、小写字母、数字、下划线和连字符：`[A-Za-z0-9_-]{1,64}`。例如 `abc123` 和 `ABC123` 是两个不同的兑换码，玩家输入时必须匹配大小写。

## 两种类型（都内置时效）

| 类型 | 行为 |
|---|---|
| `PLAYER_LIMIT` | 全服不限量，每个玩家只能领取一次 |
| `UUID_BOUND` | 只有 `uuid.whitelist` 中的玩家可以领取，每个玩家只能领取一次 |

两种类型都必须填写 `start` 和 `end`，相当于把原来的 `EXPIRING` 内置到了这两种类型里：

- `start` 之前不能领取，提示未开始。
- `end` 之后不能领取，提示已过期。
- 时间使用 `settings.time-zone` 指定的时区；`server` 表示 JVM 默认时区。
- 如果开启 `settings.auto-delete-codes.enabled`，过期定义会被后台任务自动删除。

### 固定次数

两种类型的限制都是固定的，不随配置文件改变：

- `global-limit`: 固定 `0`，表示全服不限量。
- `per-player-limit`: 固定 `1`，表示每个玩家只能领取一次。
- `period`: 已移除，不再支持周期循环。

配置里保留 `global-limit: 0` 和 `per-player-limit: 1` 只是为了方便阅读；写其他值会被忽略并输出警告。

## 通用字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `enabled` | boolean | 是否启用，默认 `true` |
| `type` | enum | `PLAYER_LIMIT` / `UUID_BOUND` |
| `display-name` | MiniMessage | GUI 显示名，可省略 |
| `start` | 时间 | **必填**，开始时间 |
| `end` | 时间 | **必填**，结束时间，必须晚于 `start` |
| `cooldown` | 时长 | 同一玩家两次领取之间的冷却，`0s` 表示无 |
| `permission` | string | 领取所需权限节点，可留空 |
| `uuid.whitelist` | UUID 列表 | 仅 `UUID_BOUND` 使用；为空时无人可领 |
| `uuid.blacklist` | UUID 列表 | 黑名单；优先级高于白名单 |
| `ip.max-claims` | int | 同一 IP 在窗口内最多领取次数，`0` 关闭 |
| `ip.max-accounts` | int | 同一 IP 在窗口内最多关联账号数，`0` 关闭 |
| `ip.window` | 时长 | IP 统计窗口，默认 `7d` |
| `rewards` | 列表 | 默认奖励；没有分支命中时作为兜底 |
| `branches` | 列表 | 有序条件分支，第一个所有条件都满足的分支生效 |

## 全服每人一次：PLAYER_LIMIT

```yaml
codes:
  PlayerOnce2026:
    enabled: true
    type: PLAYER_LIMIT
    display-name: "<aqua>全服每人限领一次</aqua>"
    start: "2026-01-01 00:00:00"
    end: "2026-12-31 23:59:59"
    global-limit: 0
    per-player-limit: 1
    cooldown: "0s"
    permission: ""
    uuid:
      whitelist: []
      blacklist: []
    ip:
      max-claims: 0
      max-accounts: 0
      window: "7d"
    rewards:
      - type: command
        command: "lp user %player% parent addtemp mvp 30d accumulate"
```

- 所有玩家都可以领取，全服不限制总份数。
- 每个 UUID 只能领取一次。
- 不需要填写 `uuid.whitelist`；即使填写也会被忽略。

## 指定玩家：UUID_BOUND

```yaml
codes:
  VipPlayerOnce7Kx9:
    enabled: true
    type: UUID_BOUND
    display-name: "<gradient:#00E0FF:#7A5CFF><bold>专属 MVP 月卡</bold></gradient>"
    start: "2026-12-01 00:00:00"
    end: "2026-12-31 23:59:59"
    global-limit: 0
    per-player-limit: 1
    cooldown: "0s"
    permission: ""
    uuid:
      whitelist:
        - "这里填该玩家的 UUID"
      blacklist: []
    ip:
      max-claims: 0
      max-accounts: 0
      window: "7d"
    rewards:
      - type: command
        command: "lp user %player% parent addtemp mvp 30d accumulate"
```

- 只有 `uuid.whitelist` 中的 UUID 可以领取。
- 白名单为空时无人可以领取。
- 每个白名单玩家也只能领取一次。

## 奖励

```yaml
rewards:
  - type: item
    material: DIAMOND
    amount: 3
    name: "<aqua>新手钻石</aqua>"
    lore:
      - "<gray>来自 YuanCode。</gray>"

  - type: money
    amount: 500

  - type: permission
    node: "yuancode.example.vip"
    duration: "30d"       # permanent 或省略 = 永久

  - type: command
    command: "give %player% cooked_beef 8"
    delay: "1m"
```

| 类型 | 必填字段 | 说明 |
|---|---|---|
| `item` | `material` | `amount` 默认 1；`name` / `lore` 支持 MiniMessage |
| `money` | `amount` | 通过 Vault 经济发放；未安装 Vault 时失败并写日志 |
| `permission` | `node` | LuckPerms 存在时走命令模板；否则使用仅在线有效的 Bukkit attachment |
| `command` | `command` | 以控制台身份执行；支持 `%player%`、`%uuid%`、`%code%`、`%world%`、`%x%`、`%y%`、`%z%` 和 PlaceholderAPI |

### 延迟发放

`delay` 支持 `500ms`、`30s`、`5m`、`2h`、`7d`。带延迟的奖励会先写入 `yuancode_pending` 表，服务器重启不会丢失；玩家离线时到期也会保留，下次进入服务器再发放。

延迟奖励的 `conditions` 在领取时立即计算，不会在延迟到期时重新计算。

## 条件

条件之间是 **AND** 关系；单个条件前加 `!` 取反。

```yaml
conditions:
  - "permission:group.vip"
  - "!permission:group.banned"
  - "world:world_nether"
  - "gamemode:survival"
  - "papi:%player_level% >= 10"
  - "papi:%player_name% contains a"
```

支持的 `papi:` 运算符：

`==`、`!=`、`>`、`>=`、`<`、`<=`、`contains`、`!contains`、`startsWith`、`endsWith`、`matches`（正则）。

## 条件分支

`branches` 是可选字段，每个兑换码独立。从上到下匹配，第一个所有条件都满足的分支生效；如果没有任何分支命中，则使用顶层 `rewards`。不需要 VIP 奖励时，直接删掉该兑换码的 `branches` 整段即可。

```yaml
rewards:
  - type: money
    amount: 500

branches:
  - id: "vip"
    conditions:
      - "permission:group.vip"
    rewards:
      - type: money
        amount: 1500
```
