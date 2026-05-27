package com.example.demo01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.demo01.ui.theme.Demo01Theme

/**
 * ## 学习要点
 *
 * 1. **@Composable 注解**：标记函数为可组合函数，用于构建 UI
 * 2. **setContent {}**：将 Compose 内容设置为 Activity 的内容视图
 * 3. **声明式 UI**：直接描述 UI 应该是什么样子，而不是如何构建它
 * 4. **Surface**：Material Design 的容器组件，提供背景色、阴影等
 * 5. **Modifier**：修饰符用于装饰或添加行为到 UI 元素
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Demo01Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Greeting("Hello, Jetpack Compose!")
                }
            }
        }
    }
}

@Composable
fun Greeting(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
