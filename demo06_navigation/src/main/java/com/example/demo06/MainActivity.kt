package com.example.demo06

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.demo06.ui.theme.Demo06Theme

/**
 * ## 学习要点：页面导航基础
 *
 * ### 核心概念
 *
 * | 组件 | 说明 |
 * |------|------|
 * | `NavController` | 导航控制器，管理返回栈和页面跳转 |
 * | `NavHost` | 导航容器，定义所有路由（页面） |
 * | `composable()` | 在 NavHost 中注册一个页面 |
 * | `navigate(route)` | 跳转到指定页面 |
 * | `popBackStack()` | 返回上一页 |
 *
 * ### 导航架构
 * ```
 * MainActivity
 *   └─ ComposeNavApp
 *       ├─ NavHost (startDestination = "list")
 *       │   ├─ "list" → ContactListPage
 *       │   └─ "detail/{name}/{phone}/{email}" → ContactDetailPage
 *       └─ NavController 管理跳转和返回
 * ```
 *
 * ### 最佳实践
 * - 页面通过 lambda 接收导航回调，而不是直接持有 NavController
 * - 使用字符串路由传参（简单场景）
 * - ViewModel 配合 SavedStateHandle 处理导航参数（复杂场景）
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo06Theme {
                ComposeNavApp()
            }
        }
    }
}

// ============================================================
// 导航宿主
// ============================================================

@Composable
fun ComposeNavApp() {
    // 创建 NavController
    val navController = rememberNavController()

    // NavHost 定义导航图
    NavHost(
        navController = navController,
        startDestination = "list"  // 起始页面
    ) {
        // 页面1：联系人列表
        composable("list") {
            ContactListPage(
                onContactClick = { name, phone, email ->
                    // 跳转到详情页，通过路由传参
                    navController.navigate("detail/$name/$phone/$email")
                }
            )
        }

        // 页面2：联系人详情
        composable("detail/{name}/{phone}/{email}") { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            val email = backStackEntry.arguments?.getString("email") ?: ""

            ContactDetailPage(
                name = name,
                phone = phone,
                email = email,
                onBack = {
                    navController.popBackStack()  // 返回上一页
                }
            )
        }
    }
}

// ============================================================
// 数据模型
// ============================================================
data class NavContact(val name: String, val phone: String, val email: String)

val navContacts = listOf(
    NavContact("张三", "13800001001", "zhangsan@example.com"),
    NavContact("李四", "13800001002", "lisi@example.com"),
    NavContact("王五", "13800001003", "wangwu@example.com"),
    NavContact("赵六", "13800001004", "zhaoliu@example.com"),
    NavContact("孙七", "13800001005", "sunqi@example.com"),
    NavContact("周八", "13800001006", "zhouba@example.com"),
    NavContact("刘德华", "13800001007", "liudehua@example.com"),
    NavContact("张学友", "13800001008", "zhangxueyou@example.com"),
)

// ============================================================
// 页面1：联系人列表
// ============================================================

/**
 * ContactListPage — 列表页
 *
 * 通过 onContactClick 回调通知导航组件跳转，
 * 而非直接持有 NavController，符合解耦原则。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListPage(
    onContactClick: (name: String, phone: String, email: String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("联系人列表") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(navContacts, key = { it.phone }) { contact ->
                NavContactItem(
                    contact = contact,
                    onClick = {
                        onContactClick(contact.name, contact.phone, contact.email)
                    }
                )
            }
        }
    }
}

@Composable
fun NavContactItem(contact: NavContact, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = contact.phone,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Text(
                text = "›",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

// ============================================================
// 页面2：联系人详情
// ============================================================

/**
 * ContactDetailPage — 详情页
 *
 * 接收导航参数展示详情，通过 onBack 回调返回上一页。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailPage(
    name: String,
    phone: String,
    email: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // 头像
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(32.dp))

            // 详细信息卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DetailRow(icon = Icons.Default.Phone, label = "电话", value = phone)
                    Spacer(modifier = Modifier.height(12.dp))
                    DetailRow(icon = Icons.Default.Email, label = "邮箱", value = email)
                }
            }
        }
    }
}

@Composable
fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
