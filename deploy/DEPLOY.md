# LumenGear v0.4 部署说明

这份说明写给第一次把网站放到云服务器上的人。服务器按阿里云或腾讯云的轻量应用服务器来写，系统是 Ubuntu 22.04 或 24.04，2 核、内存 2 GB 到 4 GB。

做完以后，别人用浏览器打开 `http://服务器公网IP` 就能用。这一版先不上域名，也不上 HTTPS。

手机摄像头扫二维码一般要求 HTTPS，所以这一版先不要指望手机直接扫。领用和归还页面还在，可以把二维码内容粘贴进去再点识别。

## 开始之前要准备的三样东西

1. 能用 SSH 登录这台服务器。
2. 云控制台里找到这台机器的安全组或防火墙，准备放行 TCP 80 端口。
3. 自己想好三个秘密，先写在纸上，不要发到聊天里：
   - 数据库密码
   - JWT 密钥：一串至少 32 个字符的随机字母和数字
   - 第一个管理员的登录密码：至少 8 位

生产环境不会创建演示账号 `admin` / `admin123`、`staff` / `staff123`、`borrower` / `borrower123`。本地开发不受影响。

## 1. 在服务器上安装运行所需的软件

下面的命令都在服务器上执行。`sudo` 会问你的登录密码。

```bash
sudo apt update
sudo apt install -y openjdk-17-jre-headless mysql-server nginx
java -version
mysql --version
nginx -v
```

`java -version` 里要能看到 17。不需要在服务器上安装 Maven 或 Node，打包可以在你自己的电脑上做，再把成品拷上来。内存只有 2 GB 时，不要在服务器上编译。

## 2. 创建数据库和账号

```bash
sudo mysql
```

进入 MySQL 后粘贴下面几行。把 `换成你的数据库密码` 换成你准备好的密码。密码不要有空格，也不要有 `#`。

```sql
CREATE DATABASE IF NOT EXISTS lumengear CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'lumengear'@'localhost' IDENTIFIED BY '换成你的数据库密码';
GRANT ALL PRIVILEGES ON lumengear.* TO 'lumengear'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

## 3. 在自己的电脑上打包

电脑上需要 JDK 17、Maven 和 Node.js 18 或更高。在仓库根目录执行：

```bash
cd backend
mvn -DskipTests package
cd ../frontend
npm install
npm run build
```

成功以后会有这两个结果：

- `backend/target/lumengear-backend-0.4.0.jar`
- `frontend/dist/` 整个目录

前端打包后请求的是同一个网站下的 `/api`，不会写死 `localhost`。

## 4. 把文件放到服务器

把你的电脑上的仓库路径和服务器 IP 换成自己的。下面用 `scp`，在你自己的电脑上执行。

```bash
ssh 你的用户名@服务器IP 'sudo mkdir -p /opt/lumengear/frontend && sudo chown -R "$USER" /opt/lumengear'
scp backend/target/lumengear-backend-0.4.0.jar 你的用户名@服务器IP:/opt/lumengear/lumengear.jar
scp -r frontend/dist/. 你的用户名@服务器IP:/opt/lumengear/frontend/
scp deploy/.env.example 你的用户名@服务器IP:/opt/lumengear/.env
```

然后登录服务器，编辑环境文件：

```bash
nano /opt/lumengear/.env
```

按文件里的说明改这几项，保存后退出：

- `DB_PASSWORD`：第 2 步设的数据库密码
- `JWT_SECRET`：至少 32 个字符的随机串
- `INITIAL_ADMIN_PASSWORD`：你要用来登录网站的管理员密码，至少 8 位
- `INITIAL_ADMIN_USERNAME`：可以保持 `admin`，也可以改成别的登录名

`SPRING_PROFILES_ACTIVE` 必须是 `prod`。改成别的就会回到开发模式，演示账号会重新出现。

## 5. 建立一个只跑网站的系统用户

```bash
sudo useradd --system --home /opt/lumengear --shell /usr/sbin/nologin lumengear
sudo chown -R lumengear:lumengear /opt/lumengear
sudo chown root:root /opt/lumengear/.env
sudo chmod 600 /opt/lumengear/.env
sudo chmod -R a+rX /opt/lumengear/frontend
```

`.env` 只留给 root 看。systemd 以 root 身份读取它，再把变量交给网站进程。网页文件要让 Nginx 能读，所以给了其他人读取权限。

## 6. 让后端开机自启

把仓库里的服务文件拷到 systemd。如果文件还在你上传的位置，也可以从本机再 `scp` 一次 `deploy/systemd/lumengear.service`。

```bash
sudo cp /path/to/lumengear.service /etc/systemd/system/lumengear.service
sudo systemctl daemon-reload
sudo systemctl enable --now lumengear
sudo systemctl status lumengear
```

`status` 里应该是 `active (running)`。如果失败，看日志：

```bash
sudo journalctl -u lumengear -n 80 --no-pager
```

常见原因：

- `.env` 里密码或 `JWT_SECRET` 还是 `change-me`
- `JWT_SECRET` 短于 32 个字符
- 数据库用户或密码和 MySQL 里不一致
- 没设 `INITIAL_ADMIN_PASSWORD`，而库里还没有用户

改完 `.env` 后执行：

```bash
sudo systemctl restart lumengear
```

## 7. 用 Nginx 把网页和接口放在同一个地址

```bash
sudo cp /path/to/lumengear.conf /etc/nginx/sites-available/lumengear
sudo ln -sf /etc/nginx/sites-available/lumengear /etc/nginx/sites-enabled/lumengear
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo systemctl reload nginx
```

`nginx -t` 必须显示 `syntax is ok`。Nginx 会：

- 用 `/opt/lumengear/frontend` 里的页面
- 把以 `/api/` 开头的请求转给本机 8080 端口的 Java 程序

## 8. 放行 80 端口

服务器本机：

```bash
sudo ufw allow OpenSSH
sudo ufw allow 80/tcp
sudo ufw --force enable
sudo ufw status
```

还要到云控制台做一次，只改服务器防火墙是不够的：

- 阿里云轻量：防火墙规则，放行 TCP 80
- 腾讯云轻量：防火墙，放行 TCP 80

不要为了省事把 3306 或 8080 对公网开放。数据库和 Java 只给本机用。

## 9. 检查是否成功

在服务器上：

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1/
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1/api/auth/me
```

第一行应是 `200`。第二行应是 `401` 或 `403`，表示接口在，但还没登录。

在自己的电脑浏览器打开 `http://服务器公网IP`。用 `.env` 里的 `INITIAL_ADMIN_USERNAME` 和 `INITIAL_ADMIN_PASSWORD` 登录。登录成功后：

1. 打开「用户与权限」，新建器材管理员和借用人。他们的密码由你当场设置。
2. 打开「器材档案」，新建真实器材。生产环境不会预置那三台演示相机。

如果登录页能打开但登录失败，先看 `sudo journalctl -u lumengear -n 80 --no-pager`。

## 以后怎么更新版本

在自己的电脑上重新打包，然后：

```bash
scp backend/target/lumengear-backend-0.4.0.jar 你的用户名@服务器IP:/tmp/lumengear.jar
scp -r frontend/dist/. 你的用户名@服务器IP:/tmp/lumengear-frontend/
```

在服务器上：

```bash
sudo systemctl stop lumengear
sudo cp /tmp/lumengear.jar /opt/lumengear/lumengear.jar
sudo rm -rf /opt/lumengear/frontend
sudo mkdir -p /opt/lumengear/frontend
sudo cp -a /tmp/lumengear-frontend/. /opt/lumengear/frontend/
sudo chown -R lumengear:lumengear /opt/lumengear
sudo chown root:root /opt/lumengear/.env
sudo chmod 600 /opt/lumengear/.env
sudo chmod -R a+rX /opt/lumengear/frontend
sudo systemctl start lumengear
```

后端启动时会自己补上新的数据库结构，不需要手工改表。更新前先做一次下面的备份。

## 怎么备份数据库

```bash
sudo mkdir -p /var/backups/lumengear
sudo mysqldump -u lumengear -p lumengear > /tmp/lumengear.sql
sudo mv /tmp/lumengear.sql /var/backups/lumengear/lumengear-$(date +%F).sql
sudo chmod 600 /var/backups/lumengear/lumengear-$(date +%F).sql
```

`-p` 会问数据库密码。建议每周做一次，并把 sql 文件下载到自己的电脑。

恢复（会覆盖当前库里的数据，先确认文件是对的）：

```bash
sudo mysql lumengear < /var/backups/lumengear/lumengear-2026-12-03.sql
sudo systemctl restart lumengear
```

## 这一版先不做的事

- 域名和 HTTPS。以后加上证书后，手机摄像头扫码才比较可靠。
- 不要把 `.env`、数据库密码或 `JWT_SECRET` 发到仓库或聊天里。
