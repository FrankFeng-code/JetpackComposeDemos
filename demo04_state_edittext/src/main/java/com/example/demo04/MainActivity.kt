package com.example.demo04

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo04.ui.theme.Demo04Theme

/**
 * ## 学习要点：State 与 Edit 控件
 *
 * ### 核心概念
 *
 * 1. **mutableStateOf** — 创建可观察的状态变量，值变化时 Compose 自动重组相关 UI
 * 2. **remember** — 在重组过程中保留状态，避免每次重组都重新创建变量
 * 3. **by 委托** — 使用 Kotlin 属性委托简化 state.value 的读写
 *    - 需要导入：`import androidx.compose.runtime.getValue` 和 `setValue`
 * 4. **TextField / OutlinedTextField** — 文本输入框，需要 value 和 onValueChange 两个参数
 * 5. **重组触发** — 当 mutableStateOf 的值变化时，读取该值的所有 Composable 函数自动重组
 *
 * ### State 与 ViewModel 中的 LiveData 的区别
 *
 * | 特性 | mutableStateOf | LiveData |
 * |------|---------------|----------|
 * | 作用域 | Composable 内部（组合中） | ViewModel |
 * | 生命周期感知 | 需配合 rememberSaveable | 天然支持 |
 * | 用途 | UI 本地状态 | 跨组件共享状态 |
 *
 * ### 关键代码模式
 * ```kotlin
 * var name by remember { mutableStateOf("") }
 * OutlinedTextField(
 *     value = name,              // 从状态读取
 *     onValueChange = { name = it }  // 更新状态 → 触发重组
 * )
 * ```
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo04Theme {
                UserFormScreen()
            }
        }
    }
}

@Composable
fun UserFormScreen() {
    // ====== 状态定义 ======
    // remember 确保重组后变量不被重置
    // mutableStateOf 让 Compose 追踪变量变化并自动重组

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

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
                text = "State 与 EditText 演示",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            // ====== 输入区域 ======
            Text(text = "📝 用户信息表单", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("姓名") },
                placeholder = { Text("请输入姓名") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = age,
                onValueChange = { newValue ->
                    // 只允许输入数字
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        age = newValue
                    }
                },
                label = { Text("年龄") },
                placeholder = { Text("请输入年龄") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("邮箱") },
                placeholder = { Text("example@mail.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("手机号") },
                placeholder = { Text("请输入手机号") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // ====== 实时预览区域 ======
            // 这里的 UI 会随上方输入框的值变化而自动更新
            Text(text = "👁 实时预览", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            PreviewCard(
                name = name,
                age = age,
                email = email,
                phone = phone
            )

            // ====== 状态变化说明 ======
            Text(
                text = "原理说明",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "每次在输入框中输入内容，onValueChange 回调就会更新 " +
                       "mutableStateOf 变量。Compose 检测到状态变化后，\n" +
                       "会自动重组（重新调用）读取了该变量的 Composable 函数，\n" +
                       "从而刷新下方的预览卡片。\n\n" +
                       "这就是 Compose 声明式 UI 的核心：\n" +
                       "「UI = f(state)」—— UI 是状态的函数。",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                lineHeight = 22.sp
            )
        }
    }
}

/**
 * 预览卡片 — 纯展示组件
 *
 * 不持有状态，状态由父组件传入。
 * 当 name/age/email/phone 任一参数变化时，Compose 自动重组此函数。
 */
@Composable
fun PreviewCard(name: String, age: String, email: String, phone: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InfoRow("姓名", name)
            InfoRow("年龄", age)
            InfoRow("邮箱", email)
            InfoRow("手机", phone)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = "$label：${value.ifEmpty { "（未填写）" }}",
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}
