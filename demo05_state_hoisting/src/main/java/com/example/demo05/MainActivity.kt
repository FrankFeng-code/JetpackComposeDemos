package com.example.demo05

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo05.ui.theme.Demo05Theme

/**
 * ## 学习要点：状态提升 (State Hoisting)
 *
 * ### 核心思想
 *
 * **状态提升**是指将状态从子组件移到父组件，使子组件变为**无状态**。
 * 这是实现**单向数据流 (UDF)** 的关键模式。
 *
 * ### 单向数据流模型
 * ```
 * ┌─────────────────────┐
 * │  ContactListScreen  │  ← 持有状态（所有状态在这里）
 * │  - searchQuery      │
 * │  - contacts list    │
 * └───────┬──────┬──────┘
 *         │      │  value下降 →      ← 事件上升 (onValueChange)
 *         ▼      │
 * ┌───────────────┴────┐   ┌──────────────────┐
 * │  SearchBar         │   │  ContactList      │
 * │  (无状态)          │   │  (无状态)         │
 * └────────────────────┘   └──────────────────┘
 * ```
 *
 * ### 状态提升的三条规则
 * 1. 状态应提升到**使用它的所有组件的共同最低父项**
 * 2. 状态应提升到**它可以发生变化的最高级别**
 * 3. 如果两个状态响应相同事件，应**一起提升**
 *
 * ### 无状态组件的典型模式
 * ```kotlin
 * @Composable
 * fun MyComponent(
 *     value: T,                    // 当前值（状态下降）
 *     onValueChange: (T) -> Unit   // 变更回调（事件上升）
 * )
 * ```
 *
 * ### 本 Demo 演示
 * - SearchBar 是无状态的：只接收 query 和 onQueryChange
 * - ContactList 是无状态的：只接收过滤后的联系人列表
 * - ContactListScreen 持有所有状态，作为单一数据源
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo05Theme {
                ContactListScreen()
            }
        }
    }
}

// ============================================================
// 数据模型
// ============================================================
data class Contact(val name: String, val phone: String, val email: String)

val sampleContacts = listOf(
    Contact("张三", "13800001001", "zhangsan@example.com"),
    Contact("李四", "13800001002", "lisi@example.com"),
    Contact("王五", "13800001003", "wangwu@example.com"),
    Contact("赵六", "13800001004", "zhaoliu@example.com"),
    Contact("孙七", "13800001005", "sunqi@example.com"),
    Contact("周八", "13800001006", "zhouba@example.com"),
    Contact("刘德华", "13800001007", "liudehua@example.com"),
    Contact("张学友", "13800001008", "zhangxueyou@example.com"),
    Contact("郭富城", "13800001009", "guofucheng@example.com"),
    Contact("黎明", "13800001010", "liming@example.com"),
)

// ============================================================
// 有状态父组件 — 持有所有状态
// ============================================================

/**
 * ContactListScreen — 状态持有者（有状态组件）
 *
 * 职责：
 * 1. 持有 searchQuery 状态
 * 2. 根据 searchQuery 过滤联系人
 * 3. 将状态通过参数传递给无状态子组件
 */
@Composable
fun ContactListScreen() {
    var searchQuery by remember { mutableStateOf("") }

    // 根据搜索词过滤联系人（每次 searchQuery 变化自动重新计算）
    val filteredContacts = if (searchQuery.isBlank()) {
        sampleContacts
    } else {
        sampleContacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.phone.contains(searchQuery)
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "状态提升演示",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            // ====== 无状态子组件1：SearchBar ======
            // 「状态下降」：searchQuery 传入
            // 「事件上升」：通过 onQueryChange 回调通知父组件
            SearchBar(
                query = searchQuery,            // value 下降 ↓
                onQueryChange = { searchQuery = it }  // 事件上升 ↑
            )

            Text(
                text = "共 ${filteredContacts.size} 个联系人",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            // ====== 无状态子组件2：ContactList ======
            // 「状态下降」：过滤后的列表传入
            ContactList(contacts = filteredContacts)

            HorizontalDivider()

            // 原理说明
            Text(text = "数据流示意", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                text = "1. 用户在 SearchBar 中输入 → onQueryChange 回调触发\n" +
                       "2. ContactListScreen 更新 searchQuery 状态\n" +
                       "3. Compose 检测到变化 → 重新过滤列表并重组 UI\n" +
                       "4. 新的数据通过参数 (value) 传递给子组件\n\n" +
                       "子组件无需知道状态变化的细节，只需响应传入的参数。\n" +
                       "这就是 「单向数据流 (UDF)」 + 「状态提升」。",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                lineHeight = 20.sp
            )
        }
    }
}

// ============================================================
// 无状态子组件
// ============================================================

/**
 * SearchBar — 无状态组件
 *
 * 不持有 query 状态，完全由父组件控制。
 * 这样的组件更容易测试和复用。
 */
@Composable
fun SearchBar(
    query: String,                      // ← 状态从父组件下降
    onQueryChange: (String) -> Unit     // ← 事件上升到父组件
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("搜索联系人姓名或电话...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "搜索")
        },
        singleLine = true
    )
}

/**
 * ContactList — 无状态组件
 *
 * 只负责展示传入的联系人列表，不关心数据如何产生。
 */
@Composable
fun ContactList(contacts: List<Contact>) {
    if (contacts.isEmpty()) {
        Text(
            text = "没有找到匹配的联系人",
            modifier = Modifier.padding(vertical = 32.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(contacts, key = { it.phone }) { contact ->
                ContactItem(contact = contact)
            }
        }
    }
}

/**
 * ContactItem — 无状态组件
 *
 * 展示单个联系人的信息。
 */
@Composable
fun ContactItem(contact: Contact) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${contact.phone}  |  ${contact.email}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}
