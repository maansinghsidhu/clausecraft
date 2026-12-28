# 隐私政策 — ClauseCraft

**生效日期：** 2026 年 12 月 27 日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**地址：** 89 Queens Head Road, Birmingham, UK  

## 1. 本地优先处理
ClauseCraft 旨在使用离线规则引擎与本地 Room / DataStore 存储，直接在您的设备上分析合同、NDA 与工作说明书（SOW）。核心扫描、8 维度风险热力图以及需求蔓延费率模拟器均无需创建账号，也无需网络连接。

## 2. 可选云端功能（Pro 与同步）
- **多模态 AI 修订分析：** 仅当您明确触发 Pro 版 Gemini 2.5 Flash AI 分析时，所选的合同摘录、PDF 或截图才会通过 HTTPS 安全传输至 Google Firebase AI Logic 以生成修订建议。
- **可选 Google 登录与云端同步：** 如果您选择通过 Google Credential Manager 登录，ClauseCraft 将针对专属 Identity Platform 租户（`clausecraft-b1rp2`）进行身份验证，并将您同步的合同元数据严格存储在 Cloud Firestore（`clausecraft`）中您的私有用户路径（`/users/{uid}/...`）下。
- **Google Play 结算：** 订阅与终身买断均由 Google Play 处理；Northfield Software LTD 绝不会接收或存储支付卡号。

## 3. 权限与数据控制
ClauseCraft 不请求任何敏感运行时权限（无相机、通讯录或宽泛存储权限）。文档与图片导入使用 Android 存储访问框架（SAF）及零权限照片选择器（Photo Picker）。您可以在保险库内删除已保存的合作项目，或通过 [Northfield 隐私门户](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft) 请求删除账号数据。