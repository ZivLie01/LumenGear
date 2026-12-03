# LumenGear v0.4 生产部署指南

本指南适用于 2 核 2G / 2 核 4G 的 Ubuntu / Debian 轻量应用服务器。为避免小内存服务器本机编译卡死，建议**在本地开发机打包后上传产物**。

## 1. 本地打包

### 1.1 打包后端 JAR

```bash
cd backend
mvn clean package -DskipTests
```

产物位于 `backend/target/lumengear-backend-0.4.0.jar`。

### 1.2 打包前端静态资源

```bash
cd frontend
npm ci
npm run build
```

产物位于 `frontend/dist/`。生产构建默认通过 `frontend/.env.production` 隐藏登录页演示账号，所有接口请求均走同源 `/api`。

## 2. 服务器基础环境

```bash
sudo apt update
sudo apt install -y openjdk-17-jre-headless mysql-server nginx
```

创建应用目录与配置目录：

```bash
sudo mkdir -p /opt/lumengear/frontend /etc/lumengear
```

## 3. 初始化 MySQL 8

```sql
CREATE DATABASE IF NOT EXISTS lumengear CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'lumengear'@'127.0.0.1' IDENTIFIED BY '请替换为强密码';
GRANT ALL PRIVILEGES ON lumengear.* TO 'lumengear'@'127.0.0.1';
FLUSH PRIVILEGES;
```

表结构由后端首次启动时通过 Flyway 自动创建，不需要手工建表。

## 4. 上传产物与配置环境变量

将本地产物上传至服务器：

```bash
scp backend/target/lumengear-backend-0.4.0.jar user@你的服务器IP:/tmp/lumengear-backend.jar
scp -r frontend/dist/* user@你的服务器IP:/tmp/lumengear-dist/
scp deploy/.env.example deploy/lumengear.service deploy/nginx-lumengear.conf user@你的服务器IP:/tmp/
```

在服务器上放置文件并配置权限：

```bash
sudo mv /tmp/lumengear-backend.jar /opt/lumengear/lumengear-backend.jar
sudo rm -rf /opt/lumengear/frontend/* && sudo mv /tmp/lumengear-dist/* /opt/lumengear/frontend/
sudo cp /tmp/.env.example /etc/lumengear/lumengear.env
sudo chmod 600 /etc/lumengear/lumengear.env
sudo chown -R www-data:www-data /opt/lumengear /etc/lumengear/lumengear.env
```

编辑 `/etc/lumengear/lumengear.env`，填入真实值：

- `DB_PASSWORD`：第 3 步设置的数据库密码
- `JWT_SECRET`：至少 32 位随机密钥（可执行 `openssl rand -base64 48` 生成）
- `INITIAL_ADMIN_PASSWORD`：首次空库启动时的 `admin` 初始密码（至少 8 位）

> **安全说明**：生产模式（`SPRING_PROFILES_ACTIVE=prod`）**不会**创建 `admin123`、`staff`、`borrower` 演示账号或示例器材。空库首次启动完成后，请用 `admin` 登录后台新建真实账号与器材，并可从 `lumengear.env` 中移除 `INITIAL_ADMIN_PASSWORD`。

## 5. 配置并启动 systemd 服务

```bash
sudo mv /tmp/lumengear.service /etc/systemd/system/lumengear.service
sudo systemctl daemon-reload
sudo systemctl enable --now lumengear
sudo systemctl status lumengear
```

查看实时日志：

```bash
journalctl -u lumengear -f
```

## 6. 配置 Nginx 与安全组

```bash
sudo mv /tmp/nginx-lumengear.conf /etc/nginx/sites-available/lumengear
sudo ln -sf /etc/nginx/sites-available/lumengear /etc/nginx/sites-enabled/lumengear
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

### 云防火墙 / 安全组建议

- **仅放行 `80` 端口**（以及按需放行 `22` SSH 端口）。
- **禁止**对公网开放 `3306`（MySQL）与 `8080`（Spring Boot 后端）。
- 手机浏览器在 HTTP 环境下可以正常浏览与粘贴器材二维码；如需真机调用摄像头扫码，后续配置域名与 HTTPS 证书即可。
