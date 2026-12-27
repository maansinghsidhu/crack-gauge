# 隐私政策 — CrackGauge (`com.northfield.crackgauge`)

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** `maanindersinghsidhu@gmail.com`

## 1. 离线优先架构
CrackGauge 的裂缝宽度比对、剪切矢量分类、结构分类、逐房间缺陷记录以及 CSV/文本导出功能均 100% 离线运行。使用核心检查工具无需注册账户或登录。

## 2. 相机与本地照片存储
可选的 `CAMERA` 权限用于驱动闪光灯锁定微距分划板叠加层，并允许您将缺陷照片附加到本地房间检查日志中。照片存储在应用私有存储空间 (`files/photos/`) 中，绝不会自动上传。

## 3. 可选的专业版功能（AI 分类、计费与云同步）
- **Google Play 计费：** 订阅和终身解锁直接通过 Google Play 计费 (`billing-ktx`) 处理。CrackGauge 不会收集或存储支付卡明细。
- **Gemini 2.5 Flash AI 分类（专业版，需主动选择）：** 当您在线时明确点击 **AI 照片分类**，所选的裂缝照片和经校准的几何测量值将通过 Firebase AI Logic 发送，以生成结构化的分类指导。
- **多设备云同步（专业版，需主动选择）：** 如果您通过凭据管理器（Credential Manager）选择使用 Google 账号登录，您的房产记录、缺陷、偏好设置和 AI 分类历史将同步到项目 `fleet-02-maani` 下 `crack-gauge` 数据库中的私有租户锁定 Cloud Firestore 路径（`/users/{uid}/...`）。您可以随时登出。

## 4. 数据保留与删除
所有本地检查记录均可在应用内删除或通过卸载 CrackGauge 来清除。如需请求删除可选的 Cloud Firestore 同步记录，请发送电子邮件至 `maanindersinghsidhu@gmail.com`。

## 5. 信息性免责声明
CrackGauge 提供符合 ASHI/ACI 224R 指南的信息性视觉分类，不能替代有资质的专业结构工程师 (PE) 进行的结构检查。
