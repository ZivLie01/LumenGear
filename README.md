# LumenGear

拾光影像器材扫码借还系统。一个 Web 系统，借用人、器材管理员和管理员登录后使用不同功能。

本版本只做这条闭环：申请、审批、扫码领用、扫码归还、逾期提醒、损坏登记。领用和归还会核对镜头、电池、存储卡，并更新器材库存状态。

当前版本是 **v0.4.0**。手机和电脑都能用同一套页面：宽屏仍是 v0.2 的左侧导航，窄屏改为底部导航，宽表格在手机上变成卡片。部署到云服务器见 [deploy/DEPLOY.md](deploy/DEPLOY.md)。生产环境不会自动创建 `admin` / `staff` / `borrower` 这些演示账号。

## 环境

- JDK 17 或更高
- Maven 3.8+
- Node.js 18+
- MySQL 8

数据库连接可用环境变量覆盖：`DB_URL`、`DB_USER`、`DB_PASSWORD`。默认用户名和密码都是 `lumengear`，库名 `lumengear`。

## 1. 启动数据库

二选一。

### Docker Compose

```bash
docker compose up -d
```

### 本机 MySQL

```sql
CREATE DATABASE IF NOT EXISTS lumengear CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'lumengear'@'localhost' IDENTIFIED BY 'lumengear';
GRANT ALL PRIVILEGES ON lumengear.* TO 'lumengear'@'localhost';
```

表结构由后端启动时的 Flyway 创建，不需要手工建表。

## 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

服务地址：<http://localhost:8080>

## 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。前端把 `/api` 代理到 `8080`。

界面按 v0.2 暖石墨实心色块实现，字体随前端打包，不依赖外网字体。依赖有变化时先执行上面的 `npm install`。

## 演示账号

| 角色 | 姓名 | 用户名 | 密码 |
| --- | --- | --- | --- |
| 借用人 | 林晓 | borrower | borrower123 |
| 器材管理员 | 周衡 | staff | staff123 |
| 管理员 | 陈予 | admin | admin123 |

预置器材：

| 编号 | 名称 | 二维码内容 |
| --- | --- | --- |
| LG-CAM-001 | 索尼 A7M4 套机 | `LUMENGEAR:GEAR:lg-seed-a7m4` |
| LG-CAM-002 | 佳能 EOS R6 | `LUMENGEAR:GEAR:lg-seed-r6` |
| LG-CAM-003 | 富士 X-T5 | `LUMENGEAR:GEAR:lg-seed-xt5` |

这些密码只用于本地演示。

## 走查一条完整借还

1. 用 `borrower` 登录。打开「索尼 A7M4 套机」，提交借用申请。预计归还可以选三天后。
2. 退出后用 `staff` 登录。在「待审核」通过刚才的申请。器材变为已预约。
3. 打开「扫码领用」。把 `LUMENGEAR:GEAR:lg-seed-a7m4` 粘贴进去，或点右侧待领用记录后再识别。核对镜头、电池、存储卡的实点数量，确认领用。器材变为借出。
4. 逾期不用真的等到归还日。在 MySQL 里把这条领用的应还时间改到过去，再由器材管理员打开「逾期提醒」并点击「立即检查逾期」：

```sql
UPDATE checkout_records c
JOIN borrow_requests r ON r.id = c.request_id
SET c.due_at = '2000-01-01 00:00:00'
WHERE r.request_no = '这里换成申请单号';
```

用 `borrower` 重新登录，可以在「逾期提醒」看到这条提醒并确认。系统也会每分钟自动检查。

5. 再用 `staff` 打开「扫码归还」，扫描或粘贴同一条二维码，核对配件。若实点与档案不一致，或器材有损坏，选择「损坏」并填写说明。确认后借用单变为已归还；有损坏时器材变为损坏待修，并出现在「损坏登记」。
6. 用 `admin` 登录。查看基础统计、器材档案里的二维码，以及用户与权限。

接口级复现可以在后端和本机 MySQL 客户端都可用时运行：

```bash
python3 scripts/verify-loop.py
```

脚本会借用 `LG-CAM-001`，并在归还时把它标成损坏待修。界面走查请换一件仍是「在库」的器材，或在空库上先走界面、再跑脚本。

## 模块

- 用户与权限
- 器材档案与二维码
- 借用申请与审批
- 扫码领用与归还
- 逾期提醒
- 损坏登记与基础统计
