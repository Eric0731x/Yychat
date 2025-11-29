## 目标与边界
- 保持 Java 客户端 + Socket 服务器架构不变
- 通过小型增量功能提升演示效果与可用性
- 协议仅做少量扩展；数据库结构不改动（必要时新增头像文件夹）

## 核心功能（10项）
1. 删除好友：在好友列表中删除关系并刷新列表
2. 已读回执：会话被打开后回发已读标记，发送方看到“已读”
3. Kimi ChatBot：新增联系人“@Kimi”，客户端调用 Kimi API 展示回复
4. 消息撤回（2分钟内）：发送后限时撤回，双方气泡替换为“已撤回”
5. 表情包发送：从 `yychatClient/images` 选择 GIF/PNG/JPG 并发送/预览
6. 黑夜/白天主题切换：菜单切换暗/亮主题，应用到所有窗口
7. 好友搜索过滤：列表顶部搜索框，输入关键字即时过滤
8. 在线状态图标完善：在线绿色圆点、离线灰色，实时联动
9. 好友添加申请流程：改为申请-同意-拒绝三步，双方收到通知
10. 上传头像：用户上传头像到服务器并在列表/聊天中显示

## 附加增强（2项）
- 消息提醒：聊天窗未打开或不在前台时蜂鸣提示
- 密码加密：服务器注册写入哈希；登录兼容旧明文与新哈希

## 协议扩展
- 新增 `MessageType`（客户端与服务器两端一致，修复现有重复 ID）：
  - 删除好友：`DELETE_FRIEND` / `DELETE_FRIEND_SUCCESS` / `DELETE_FRIEND_FAILURE`
  - 已读回执：`MESSAGE_READ_RECEIPT`
  - 撤回消息：`MESSAGE_RECALL`
  - 好友申请：`ADD_FRIEND_REQUEST` / `ADD_FRIEND_APPROVE` / `ADD_FRIEND_REJECT`
  - 头像：`AVATAR_UPLOAD` / `AVATAR_REQUEST` / `AVATAR_RESPONSE`
- 表情沿用 `COMMON_CHAT_MESSAGE`，以资源名或 `isEmoji` 标记描述
- 修复现有重复：`ADD_NEW_FRIEND_FAILURE_NO_USER` 与 `ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND` 当前均为 "12"（`yychatClient/src/com/yychat/model/MessageType.java:14-15` 与服务器同处），需改为不同值

## 客户端实现点
- `ClientReceiverThread`（消息提醒/已读/撤回/表情）：
  - 新消息提醒：在 `COMMON_CHAT_MESSAGE` 分支，当聊天窗不存在时调用 `Toolkit.getDefaultToolkit().beep()`（`yychatClient/src/com/yychat/control/ClientReceiverThread.java:37-47`）
  - 已读回执：会话窗口 `FriendChat` 打开时发送 `MESSAGE_READ_RECEIPT` 给服务器
  - 撤回消息：气泡右键菜单触发，向服务器发送 `MESSAGE_RECALL`，收到后替换气泡文本
  - 表情：在输入框旁加“表情”按钮，选择 `images/` 资源并作为消息发送；`FriendChat.append` 渲染图片
- `FriendList`（删除好友/搜索/在线图标/头像/备注可选）：
  - 删除好友按钮发送 `DELETE_FRIEND`，成功后刷新好友列表
  - 搜索框按关键字过滤当前列表
  - 在线图标完善：实现 `activeOnlineFriendIcon`/`activeNewOnlineFriendIcon` 的图标渲染（当前占位，`yychatClient/src/com/yychat/control/ClientReceiverThread.java:48-57` 用到）
  - 头像显示：列表项加载 `AVATAR_REQUEST` 返回的头像字节或资源路径
- `ClientLogin`（主题切换入口/默认主题）：
  - 菜单新增主题切换项，切换全局颜色与控件前景

## 服务器实现点
- `ServerReceiverThread`（路由处理）：
  - 删除好友：接收 `DELETE_FRIEND` 调用数据库删除关系，返回成功/失败
  - 已读回执：收到 `MESSAGE_READ_RECEIPT` 后转发给消息发送者
  - 撤回消息：接收 `MESSAGE_RECALL` 后转发双方并不改数据库历史（演示为主）
  - 好友申请：处理 `ADD_FRIEND_REQUEST/APPROVE/REJECT`，审批通过后插入 `userrelation`
  - 头像：接收 `AVATAR_UPLOAD` 保存到 `avatars/<username>.png`；响应 `AVATAR_REQUEST` 返回头像字节/资源名
- `DBUtil`（数据库操作）：
  - 新增删除好友关系方法：`DELETE FROM userrelation WHERE masteruser=? AND slaveuser=? AND relationtype=?`
  - 插入好友保持现有 `insertIntoFriend`
  - 密码加密：注册时哈希写入；登录时按用户名取密码并比较哈希或明文

## 密码加密实现要点
- 算法：`SHA-256`（标准库 `MessageDigest`）
- 注册：在 `insertIntoUser` 写入 `sha256(password)`（`yychatserver2022s/src/com/yychat/control/DBUtil.java:59-72`）
- 登录：将 SQL 改为按用户名查询密码，再比较 `sha256(input)` 或旧明文等于存储（`yychatserver2022s/src/com/yychat/control/DBUtil.java:74-92`）
- `YychatServer` 保持现有注册/登录流程仅调用 `DBUtil`（`yychatserver2022s/src/com/yychat/control/YychatServer.java:56-90`）

## 新消息提醒实现要点
- 仅客户端本地提醒；不改协议
- `ClientReceiverThread` 在未打开聊天窗时蜂鸣提示；避免使用阻塞弹窗

## 头像上传实现要点
- 协议：`AVATAR_UPLOAD` 携带字节与文件名；`AVATAR_REQUEST/RESPONSE` 拉取展示
- 存储：服务器 `avatars/` 目录下以用户名命名；不改数据库表结构
- 客户端：`FriendList`/`FriendChat` 渲染头像（字节转 `ImageIcon`）

## 验收用例
- 删除好友：删除后列表即时刷新；重复删除提示失败
- 已读回执：进入会话 1s 内发送方显示“已读”
- ChatBot：对“@Kimi”发送后 2s 内出现机器人回复；异常提示
- 撤回：2 分钟内可撤回且双方显示一致
- 表情：常见格式正常发送/显示；资源缺失降级提示
- 主题：切换后所有窗口颜色一致
- 搜索/在线图标/申请流程：正常、无报错
- 头像上传：上传后能展示；拉取失败有提示
- 密码加密：新注册（哈希）与旧账户（明文）均可登录；错误密码拒绝
- 消息提醒：未打开聊天窗收到消息有蜂鸣；打开时正常追加

## 风险与注意
- `MessageType` ID 需保持唯一，两端一致；修复现有重复 ID
- `DBUtil.conn` 与 `getConnection()` 混用可能导致连接管理问题；为保持小改暂不重构
- 哈希为基础安全方案；如需更强安全（盐/BCrypt），可作为后续增强

## 交付
- 功能清单与实现指引（本文件）
- 代码插入/改动位置标注（文件路径 + 行号）
- 测试用例与验收标准

请确认该汇总与指引；确认后我将基于此逐项实现并提交可运行的增量改动。