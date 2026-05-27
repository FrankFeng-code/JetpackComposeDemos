package com.example.demo03

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo03.ui.theme.Demo03Theme

/**
 * ## 学习要点：自定义组合控件
 *
 * 1. **自定义 @Composable 函数**：将 UI 逻辑封装成可复用组件
 * 2. **参数化组件**：通过函数参数控制组件外观和行为
 * 3. **组件复用**：同一个组件在不同位置多次调用
 * 4. **Slot API**：通过 lambda 参数让调用者自定义部分内容
 * 5. **组合优于继承**：Compose 通过组合（嵌套）而非继承来构建复杂 UI
 *
 * ### 本 Demo 包含两个自定义组件：
 *
 * **RatingBar** — 星级评分组件
 * - 参数：rating (当前评分), maxStars (最大星数), onRatingChange (评分变化回调)
 * - 可复用性：任何需要评分的场景（商品、电影、文章）
 *
 * **ProfileCard** — 个人资料卡片
 * - 参数：name, role, bio, rating
 * - 内部复用了 RatingBar 组件
 * - 演示了组件的组合嵌套
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo03Theme {
                Scaffold { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "自定义组合控件演示",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )

                        // 复用同一个 ProfileCard 多次
                        ProfileCard(
                            name = "张三",
                            role = "资深 Android 工程师",
                            bio = "8年移动端开发经验，专注 Jetpack Compose 和 Kotlin 技术栈",
                            rating = 5
                        )

                        ProfileCard(
                            name = "李四",
                            role = "前端开发工程师",
                            bio = "React + Vue 全栈，最近开始学习 Compose Multiplatform",
                            rating = 4
                        )

                        ProfileCard(
                            name = "王五",
                            role = "产品经理",
                            bio = "10年互联网产品经验，善于从用户视角设计功能",
                            rating = 3
                        )

                        // 独立的 RatingBar 演示
                        Text(
                            text = "独立使用 RatingBar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        RatingBarDemo()
                    }
                }
            }
        }
    }
}

// ============================================================
// 自定义组件1: RatingBar — 星级评分
// ============================================================

/**
 * 自定义星级评分组件
 *
 * @param rating 当前评分 (0..maxStars)
 * @param maxStars 最大星数，默认 5
 * @param starSize 每颗星的大小，默认 28.dp
 * @param onRatingChange 评分变化回调，传 null 表示只读模式
 */
@Composable
fun RatingBar(
    rating: Int,
    maxStars: Int = 5,
    starSize: androidx.compose.ui.unit.Dp = 28.dp,
    onRatingChange: ((Int) -> Unit)? = null
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (star in 1..maxStars) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Star $star",
                modifier = Modifier.size(starSize),
                tint = if (star <= rating) Color(0xFFFFC107) else Color(0xFFE0E0E0)
            )
        }
    }
}

@Composable
fun RatingBarDemo() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("商品评分", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            RatingBar(rating = 4)  // 只读模式
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "4.0 / 5.0  (128 条评价)",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

// ============================================================
// 自定义组件2: ProfileCard — 个人资料卡片
// ============================================================

/**
 * 自定义个人资料卡片组件
 *
 * 特点：
 * - 接收数据参数控制显示内容
 * - 内部复用了 RatingBar 组件
 * - 通过参数控制不同实例的展示
 */
@Composable
fun ProfileCard(
    name: String,
    role: String,
    bio: String,
    rating: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = role,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                // 复用 RatingBar
                RatingBar(rating = rating)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = bio,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
