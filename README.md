# Jetpack Compose 学习指南

> 基于 [Compose 编程思想](https://developer.android.google.cn/develop/ui/compose/mental-model?hl=zh-cn) 官方文档整理
> 配套 6 个渐进式 Demo 工程，从零入门 Jetpack Compose

---

## 目录

- [1. Jetpack Compose 概述](#1-jetpack-compose-概述)
- [2. 声明式 UI vs 命令式 UI](#2-声明式-ui-vs-命令式-ui)
- [3. 核心概念速查](#3-核心概念速查)
- [4. Demo 工程详解](#4-demo-工程详解)
- [5. 进阶学习路径](#5-进阶学习路径)

---

## 1. Jetpack Compose 概述

Jetpack Compose 是 Android 推出的**声明式 UI 框架**，用 Kotlin DSL 编写界面代码，告别 XML 布局文件和 `findViewById()`。

### 与传统 View 体系的对比

| 维度 | 传统 View 体系 | Jetpack Compose |
|------|---------------|-----------------|
| **编程范式** | 命令式 | 声明式 |
| **UI 定义方式** | XML 布局文件 | Kotlin `@Composable` 函数 |
| **状态更新** | `findViewById()` + setter | 数据变化 → 自动重组 |
| **Widget 状态** | Widget 自维护内部状态 | Widget 无状态，数据驱动 |
| **布局性能** | 多层嵌套影响性能 | 单遍测量，深层嵌套无性能损失 |
| **预览** | Layout Editor / Design 视图 | `@Preview` 注解，IDE 内即时预览 |

### 核心理念

> 在概念上从头开始重新生成整个屏幕，然后仅执行必要的更改。

```
UI = f(state)
```

UI 是状态的**纯函数**：给定相同的状态，永远渲染出相同的界面。

---

## 2. 声明式 UI vs 命令式 UI

### 命令式（传统方式）

```kotlin
// 传统 View 方式：手动操作 Widget
val textView = findViewById<TextView>(R.id.greeting)
textView.text = "Hello, $name"          // 需记住设置
textView.setTextColor(Color.BLUE)        // 容易遗漏某些更新
```

### 声明式（Compose 方式）

```kotlin
// Compose 方式：描述 UI 应该是什么样子
@Composable
fun Greeting(name: String) {
    Text(
        text = "Hello, $name",
        color = Color.Blue
    )
}
// 数据变了？直接重新调用函数即可，Compose 自动处理差异更新
```

---

## 3. 核心概念速查

### 3.1 @Composable 函数

```kotlin
@Composable
fun MyComponent(data: String) {
    // 函数体描述 UI 结构
    // 无返回值，不构造 Widget 对象
}
```

**五大特性**：
1. 必须带 `@Composable` 注解
2. 接受数据作为参数
3. 无返回值
4. **幂等性**：相同参数 → 相同结果
5. **无副作用**：不修改外部可变状态

### 3.2 State（状态）

```kotlin
// 创建可观察状态
var name by remember { mutableStateOf("") }

// 使用时
TextField(value = name, onValueChange = { name = it })
```

### 3.3 Recomposition（重组）

当状态变化时，Compose 自动**重新调用**受影响的 Composable 函数：
- **智能跳过**：仅重组变化的组件
- **可能并行**：多线程执行，不能依赖执行顺序
- **可被取消**：新状态到来时，旧重组可能被中断
- **高频执行**：动画场景下可能每帧都执行

### 3.4 Modifier（修饰符）

```kotlin
Modifier
    .fillMaxWidth()     // 填充最大宽度
    .padding(16.dp)     // 内边距
    .clickable { }      // 点击事件
    .clip(CircleShape)  // 裁剪形状
```

### 3.5 状态提升 (State Hoisting)

```
有状态父组件：持有状态
    │  value 下降 ↓
    ▼
无状态子组件：只接收参数
    │  onValueChange 上升 ↑
    ▼
有状态父组件：更新状态
```

```kotlin
@Composable
fun Screen() {
    var query by remember { mutableStateOf("") }
    SearchBar(
        query = query,              // 状态下降
        onQueryChange = { query = it }  // 事件上升
    )
}
```

### 3.6 Navigation（导航）

```kotlin
// 创建 NavController
val navController = rememberNavController()

// 定义导航图
NavHost(navController, startDestination = "list") {
    composable("list") { ListPage(onClick = { navController.navigate("detail") }) }
    composable("detail") { DetailPage(onBack = { navController.popBackStack() }) }
}
```

---

## 4. Demo 工程详解

项目根目录为多模块 Android 工程，在 Android Studio 中打开即可一键运行所有 Demo。

### Demo01: Hello World

**文件**: `demo01_hello_world/src/main/java/com/example/demo01/MainActivity.kt`

**学习目标**:
- 理解 `@Composable` 注解
- 熟悉 `setContent {}` 入口
- 了解 `Surface` + `MaterialTheme` 基础结构

**关键代码**:
```kotlin
setContent {
    Demo01Theme {
        Surface(Modifier.fillMaxSize()) {
            Greeting("Hello, Jetpack Compose!")
        }
    }
}
```

---

### Demo02: 基础控件

**文件**: `demo02_basic_widgets/src/main/java/com/example/demo02/MainActivity.kt`

**学习目标**:
- 掌握 `Row` / `Column` 布局
- 了解 `Card` / `Button` / `Icon` 用法
- 学习 `Modifier` 链式调用
- 使用 `Spacer` 控制间距

**关键概念**:

| 组件 | 排列方向 | 典型场景 |
|------|---------|---------|
| `Column` | 垂直 | 表单字段、列表 |
| `Row` | 水平 | 图文并排、按钮栏 |
| `Box` | 层叠 | 徽章覆盖、浮层 |

**示例结构**:
```
Scaffold
 └─ Column (verticalArrangement = spacedBy)
     ├─ UserInfoRow      ← Row + Column 嵌套
     ├─ ActionCard       ← Card + Button
     └─ ButtonRow        ← Row 水平排列按钮
```

---

### Demo03: 自定义组合控件

**文件**: `demo03_custom_composable/src/main/java/com/example/demo03/MainActivity.kt`

**学习目标**:
- 创建参数化的自定义 `@Composable` 函数
- 组件复用：同一组件多处调用
- 组合嵌套：`ProfileCard` 内部复用 `RatingBar`

**自定义组件**:

```kotlin
// RatingBar — 星级评分组件
@Composable
fun RatingBar(
    rating: Int,
    maxStars: Int = 5,
    starSize: Dp = 28.dp,
    onRatingChange: ((Int) -> Unit)? = null  // null = 只读模式
)

// ProfileCard — 个人资料卡片
@Composable
fun ProfileCard(
    name: String,
    role: String,
    bio: String,
    rating: Int           // 内部复用 RatingBar
)
```

---

### Demo04: Edit 控件 + State

**文件**: `demo04_state_edittext/src/main/java/com/example/demo04/MainActivity.kt`

**学习目标**:
- 理解 `mutableStateOf` — 创建可观察状态
- 理解 `remember` — 重组中保留状态
- 使用 `OutlinedTextField` 文本输入
- 理解「状态变化 → 自动重组」的机制

**核心代码模式**:
```kotlin
var name by remember { mutableStateOf("") }

OutlinedTextField(
    value = name,                    // 从状态读取
    onValueChange = { name = it },   // 更新状态 → 触发重组
    label = { Text("姓名") }
)

// 下方的预览卡片会随输入自动更新
PreviewCard(name = name, ...)   // ← 参数变化时自动重组
```

**状态生命周期**:

| API | 重组保留 | 配置变更保留 | 进程死亡保留 |
|-----|---------|-------------|-------------|
| `remember` | ✅ | ❌ | ❌ |
| `rememberSaveable` | ✅ | ✅ | ❌ |
| ViewModel | ✅ | ✅ | ❌（进程内） |

---

### Demo05: 状态提升

**文件**: `demo05_state_hoisting/src/main/java/com/example/demo05/MainActivity.kt`

**学习目标**:
- 理解状态提升的核心思想
- 掌握「有状态父组件 + 无状态子组件」模式
- 理解单向数据流 (UDF)

**数据流示意**:
```
ContactListScreen (有状态)
    │
    ├── searchQuery ──────→ SearchBar (无状态)
    │    ↑ onQueryChange ──┘
    │
    └── filteredContacts ──→ ContactList (无状态)
                                 └──→ ContactItem (无状态)
```

**无状态组件的标准模式**:
```kotlin
@Composable
fun SearchBar(
    query: String,                    // value: 状态下降
    onQueryChange: (String) -> Unit   // onValueChange: 事件上升
)
```

**状态提升三条规则**:
1. 提升到使用该状态的所有组件的**最低共同父项**
2. 提升到状态可以发生变化的**最高级别**
3. 响应相同事件的两个状态应**一起提升**

---

### Demo06: 页面导航基础

**文件**: `demo06_navigation/src/main/java/com/example/demo06/MainActivity.kt`

**学习目标**:
- 创建 `NavController` 和 `NavHost`
- 定义路由页面 `composable()`
- 页面跳转 `navigate()`
- 参数传递（通过路由路径）
- 页面返回 `popBackStack()`

**导航架构**:
```
MainActivity
 └─ ComposeNavApp
     └─ NavHost(startDestination = "list")
         ├─ composable("list")
         │    └─ ContactListPage
         │         └─ onClick → navController.navigate("detail/$name/$phone/$email")
         │
         └─ composable("detail/{name}/{phone}/{email}")
              └─ ContactDetailPage
                   └─ onBack → navController.popBackStack()
```

**最佳实践**:
- 页面组件**不直接持有** `NavController`，而是通过 lambda 回调解耦
- 导航时传递最小必要信息（如 ID），复杂数据从数据层获取

---

## 5. 进阶学习路径

### 建议学习顺序

```
1. Hello World           → 理解入口和基本概念
2. 基础控件              → 掌握布局组件
3. 自定义组合控件         → 组件化思维
4. Edit + State          → 理解状态管理
5. 状态提升              → 掌握架构模式
6. 页面导航              → 多页面应用
```

### 下一步推荐

| 主题 | 说明 | 官方文档 |
|------|------|---------|
| **Material3 主题** | 自定义颜色、字体、形状 | [Material Theming](https://developer.android.google.cn/develop/ui/compose/designsystems/material3) |
| **LazyColumn / LazyGrid** | 高性能列表、网格 | [Lists and Grids](https://developer.android.google.cn/develop/ui/compose/lists) |
| **ViewModel 集成** | 生产级状态管理 | [ViewModel](https://developer.android.google.cn/topic/libraries/architecture/viewmodel) |
| **Side Effects** | LaunchedEffect, DisposableEffect | [Side Effects](https://developer.android.google.cn/develop/ui/compose/side-effects) |
| **动画** | animateAsState, AnimatedVisibility | [Animations](https://developer.android.google.cn/develop/ui/compose/animation) |
| **测试** | Compose UI 测试 | [Testing](https://developer.android.google.cn/develop/ui/compose/testing) |
| **Compose Multiplatform** | 跨平台 Compose (Android/iOS/Desktop) | [CMP](https://www.jetbrains.com/lp/compose-multiplatform/) |

---

## 工程如何运行

1. 用 Android Studio 打开 `D:\workspace\project\jetpack_compose\`
2. 等待 Gradle Sync 完成
3. 在顶部 Run Configurations 下拉中选择要运行的 Demo（如 `demo01_hello_world`）
4. 点击 Run 按钮或按 `Shift+F10`

> **注意**：如果没有 Gradle Wrapper，Android Studio 会自动生成。或手动执行 `gradle wrapper`。

---

*Generated for Jetpack Compose 学习系列 · 2026-05-26*
