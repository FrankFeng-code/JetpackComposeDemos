package com.example.demo02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo02.ui.theme.Demo02Theme

/**
 * ## 学习要点：基础控件
 *
 * 1. **Scaffold**：Material3 页面骨架，提供 topBar 等插槽
 * 2. **Row**：水平排列子元素，用 horizontalArrangement/verticalAlignment 控制对齐
 * 3. **Column**：垂直排列子元素，用 verticalArrangement/horizontalAlignment 控制对齐
 * 4. **Card**：Material 卡片容器，自带圆角和阴影
 * 5. **Modifier**：修饰符链，控制 padding、size、fillMaxWidth 等
 * 6. **Button**：Material3 按钮，支持 colors 自定义
 * 7. **Spacer**：用于在布局中创建间距
 *
 * ### Row 示例
 * ```
 * Row(verticalAlignment = Alignment.CenterVertically) {
 *     Image(...)
 *     Column { Text(...); Text(...) }
 * }
 * ```
 *
 * ### Column 示例
 * ```
 * Column(Modifier.padding(16.dp)) {
 *     Text("标题")
 *     Text("内容")
 * }
 * ```
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo02Theme {
                Scaffold { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 示例1：Row + Column 嵌套 —— 用户信息行
                        Text(
                            text = "1. Row + Column 组合",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        UserInfoRow()

                        // 示例2：带按钮的 Card
                        Text(
                            text = "2. Card + Button",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        ActionCard()

                        // 示例3：Row 水平排列按钮
                        Text(
                            text = "3. Row 按钮排列",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        ButtonRow()
                    }
                }
            }
        }
    }
}

@Composable
fun UserInfoRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // 头像占位（圆形图标）
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "头像",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "张三",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "Android 开发者 · 3 小时前在线",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun ActionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Jetpack Compose 学习之旅",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Compose 是 Android 全新的声明式 UI 框架，"
                       + "采用 Kotlin DSL 编写界面代码，"
                       + "告别 XML 布局文件。",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { /* 操作 */ }) {
                Text("了解更多")
            }
        }
    }
}

@Composable
fun ButtonRow() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(text = "点赞", icon = Icons.Default.Favorite)
        ActionButton(text = "分享", icon = Icons.Default.Share)
        ActionButton(text = "联系", icon = Icons.Default.Email)
    }
}

@Composable
fun ActionButton(text: String, icon: ImageVector) {
    Button(
        onClick = { /* 操作 */ },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Icon(icon, contentDescription = text, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text)
    }
}
