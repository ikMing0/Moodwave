# Apple-Style Login (Compose Desktop)

Kotlin + Compose Desktop 实现的苹果风格登录界面。

## 运行

需要本机已安装 Gradle 8.5+ 与 JDK 17。

```bash
gradle run
```

## 打包

```bash
gradle packageDistributionForCurrentOS
```

## 设计要点

- 浅灰渐变背景，顶部圆形 logo（Canvas 绘制苹果剪影）
- 圆角 20dp 的白色卡片，柔和阴影
- 输入框聚焦时边框高亮为 `#007AFF` 系统蓝
- 主按钮按下有轻微缩放与压色，符合 iOS HIG 视觉语言
- 复选框使用动画 ✓ 标记
- "忘记密码" 链接 hover 加粗
