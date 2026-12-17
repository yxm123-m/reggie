# 瑞吉外卖（reggie）— 第10章综合项目实战（完整版）

《Spring Boot企业级开发教程（第2版）》第10章实战项目，已实现课件全部功能：

| 课件章节 | 内容 | 状态 |
| --- | --- | --- |
| 10.2 | 开发环境搭建（Maven、依赖、配置、前端资源） | ✅ |
| 10.3.1 | 登录管理（员工登录、登录校验、退出）+ **员工注册** | ✅ |
| 10.3.2 | 分类管理（增删改查、分页） | ✅ |
| 10.3.3 | 菜品管理（图片上传、口味、起售停售、批量操作） | ✅ |
| 10.3.4 | 套餐管理（套餐菜品、起售停售） | ✅ |
| 10.3.5 | 订单明细（分页、状态流转） | ✅ |
| 10.4 | 用户端（验证码登录、地址、菜品展示、购物车、下单、我的订单） | ✅ |

## 一、技术选型

| 分类 | 选型 |
| --- | --- |
| 框架 | Spring Boot 2.7.4 |
| 持久层 | MyBatis-Plus 3.5.2 + Druid 1.2.16 |
| 数据库 | MySQL 8.0（另附 H2 免安装模式，用于快速体验） |
| 前端 | 原生 HTML + Vue 2.6 + axios（已本地化，无需联网） |
| 其他 | Lombok、fastjson、Session 会话、ThreadLocal（BaseContext） |

## 二、目录结构

```
reggie
├── pom.xml
├── run-h2.bat / run-mysql.bat         启动脚本（已内置 JDK 17 与 Maven 路径）
└── src/main
    ├── java/com/itheima/reggie
    │   ├── ReggieApplication.java     启动类（@ServletComponentScan 注册过滤器）
    │   ├── common/                    R、BaseContext、全局异常、JacksonObjectMapper、公共字段填充
    │   ├── config/                    WebMvcConfig（静态资源+消息转换器）、MybatisPlusConfig（分页）
    │   ├── controller/                Employee、Category、Dish、Setmeal、Order、User、
    │   │                              AddressBook、ShoppingCart、Common（上传下载）
    │   ├── dto/                       DishDto、SetmealDto、OrdersDto
    │   ├── entity/                    Employee、Category、Dish、DishFlavor、Setmeal、
    │   │                              SetmealDish、Orders、OrderDetail、User、AddressBook、ShoppingCart
    │   ├── filter/LoginCheckFilter.java   登录校验 + 管理端/用户端身份隔离
    │   ├── mapper/                    11 个 Mapper（继承 BaseMapper）
    │   ├── service/(impl)/            Dish、Setmeal、Orders、ShoppingCart 等业务实现
    │   └── utils/ValidateCodeUtils.java   随机验证码
    └── resources
        ├── application.yml            MySQL 配置（默认）
        ├── application-h2.yml         H2 配置（免安装体验）
        ├── db/db_reggie.sql           全量建表 + 演示数据（admin、菜品、套餐、订单）
        ├── db/schema-h2.sql、data-h2.sql
        ├── db/upgrade_add_unique_username.sql   存量库补 username 唯一索引
        ├── backend/                   管理端
        │   ├── index.html             后台首页（模块入口）
        │   ├── page/login/login.html、register.html
        │   ├── page/category/list.html、page/dish/list.html、
        │   │   page/setmeal/list.html、page/order/list.html
        │   ├── styles/login.css、index.css、admin.css
        │   └── plugins/               vue、axios、app-guard.js
        └── front/                     用户端（手机端）
            ├── index.html             点餐首页（分类、菜品/套餐、购物车、结算）
            ├── page/login.html        手机号验证码登录
            ├── page/order.html        我的订单
            ├── page/address.html      地址管理
            └── styles/front.css
```

## 三、环境要求与启动

- JDK 17（课件为 JDK 11，11 也可运行；**不要用 JDK 22**，Spring Boot 2.7 不支持）
- Maven 3.6+、MySQL 8.0（可选）

### 别人 clone 之后怎么跑（三步）

1. **环境**：JDK 17 + Maven（用 IDEA 的话它会自己下载依赖，不用装 Maven）
2. **选一种数据库**
   - 图省事、只想看效果：用 H2，什么都不用装，直接 `run-h2.bat`
   - 要完整数据（菜品/订单/用户）：用 MySQL，先建库导脚本，见方式 B
3. **启动后访问** http://localhost:8080/backend/page/login/login.html

默认管理员账号 `admin / Admin@123456` 在两个库里都有；也可以在登录页点「立即注册」自己建账号
（密码需 ≥8 位且含特殊字符）。顾客端入口 `/front/index.html`，手机号 `13800138000`，验证码会显示在页面上。

> **数据库口令不用改代码**：`application.yml` 里写的是 `${DB_PASSWORD:123456}` 这种形式，
> 你自己的 MySQL 口令不是 123456 时，设置环境变量 `DB_PASSWORD=你的口令` 即可，
> 也可以用 `DB_USERNAME` / `DB_URL` 覆盖用户名和连接串。

### 方式 A：H2 文件库（零配置，推荐先跑通）

数据保存在项目目录 `./data/reggie.mv.db`，**重启不会丢**；想重置演示数据，停服务后删掉 `data` 目录再启动即可。

```bash
run-h2.bat
# 或：mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### 方式 B：MySQL（当前正在使用）

**启动数据库**（二选一）：

- **本地实例（无需管理员，已配好）**：双击 `start-db.bat`
  数据目录 `C:\Users\YXM\reggie-mysql\data`，端口 3306，账号 `root / 123456`。
  注意：`mysqld` 是用户进程，**重启电脑后要先跑一次 `start-db.bat`**。
- **系统服务（需要管理员权限）**：管理员 PowerShell 执行 `Start-Service MySQL84`
  用这条路径时请把 `application.yml` 的 root 密码改成你自己实例的真实密码。

**导入数据**（新库或想重置时执行一次）：

```bash
mysql -uroot -p123456 --default-character-set=utf8mb4 < src/main/resources/db/db_reggie.sql
```

> Windows 下 mysql 客户端默认字符集不是 utf8mb4，不加 `--default-character-set=utf8mb4` 会报
> `Data too long for column 'name'`（脚本里已加 `SET NAMES utf8mb4;`，仍建议带上参数）。

**启动应用**：`run-mysql.bat`，或 IDEA 里选 `ReggieApplication (mysql)`。默认 profile 就是 MySQL，不需要额外参数。

### 访问地址

| 端 | 页面 | 地址 |
| --- | --- | --- |
| 管理端 | 员工登录 | http://localhost:8080/backend/page/login/login.html |
| 管理端 | 员工注册 | http://localhost:8080/backend/page/login/register.html |
| 管理端 | 后台首页 | http://localhost:8080/backend/index.html |
| 管理端 | 分类 / 菜品 / 套餐 / 订单 | `/backend/page/{category,dish,setmeal,order}/list.html` |
| 用户端 | 点餐首页 | http://localhost:8080/front/index.html |
| 用户端 | 登录 / 订单 / 地址 | `/front/page/{login,order,address}.html` |
| 同屏演示 | 顾客端 + 商家后台并排 | http://localhost:8080/backend/page/switch.html |

### 在两端之间快速切换

所有管理端与用户端页面的**右下角都有悬浮切换器**：「🛠 商家后台 / 🍽 顾客端」，当前一端高亮，点另一端即可跳转。
每一端都会记住你最后停留的页面，切回来直接回到那一页（登录页、注册页不参与记忆）。

商家后台里还多一个「⧉ 并排」，打开 `backend/page/switch.html`：左边 420px 的顾客端、右边商家后台订单页，
可以现场演示「顾客下单 → 商家接单」的完整链路。实现见 `backend/plugins/role-switch.js`（在 iframe 里会自动隐藏，避免一屏出现多个切换器）。

### 账号

| 端 | 账号 | 密码 / 验证码 | 说明 |
| --- | --- | --- | --- |
| 管理端 | admin | Admin@123456 | 管理员 |
| 管理端 | test | Test@123456 | 已禁用，验证「账号已禁用」 |
| 用户端 | 13800138000 | 页面点击「获取验证码」 | 演示环境验证码直接显示在页面提示与服务端日志 |

> 管理端也可在登录页点「立即注册」自助创建账号，用户名唯一（数据库 `idx_username` 唯一索引 + 代码校验双保险）。
>
> **密码策略**：至少 8 位、必须包含特殊字符（非字母数字），且**区分大小写**。
> 规则同时作用于「注册」「登录前置校验」，实现见 `common/PasswordPolicy.java`；
> 登录时 `Abc@1234` 与 `abc@1234` 是两个不同的密码，服务端只做精确比对，不做任何大小写归一化。
> 登录框**用户名或手机号都可以**：先按用户名查，查不到再按手机号查。

## 四、功能实现要点

### 登录 / 注册（10.3.1）
- `EmployeeController#login`：MD5 加密 → 按用户名查询 → 密码比对 → 状态校验 → 员工 id 存 Session。
- `#register`：用户名/密码校验 → 唯一性检查 → MD5 → 默认启用；并发时靠唯一索引兜底，捕获 `DataIntegrityViolationException` 返回「用户名已存在」。
- `LoginCheckFilter`：`@WebFilter("/*")` + AntPathMatcher 白名单；**同一浏览器同时有员工/用户两个 Session 时，用户端接口优先取 `user`**，否则会拿员工 id 查用户数据。

### 菜品管理（10.3.3）
- `GET /dish/page`（含分类名称）、`GET /dish/{id}`（含口味）、`POST/PUT/DELETE /dish`、`POST /dish/status/{status}`、`GET /dish/list`。
- 图片：`POST /common/upload` 保存到 `reggie.path`（默认 `${user.home}/reggie/img/`），`GET /common/download?name=` 以流输出。
- 口味：`dish_flavor` 表，先删后插；被套餐关联或起售中的菜品禁止删除（`CustomException`）。

### 套餐管理（10.3.4）
- `SetmealServiceImpl` 同时维护 `setmeal` 与 `setmeal_dish`；起售中的套餐禁止删除。

### 订单（10.3.5 / 10.4.5）
- `GET /order/page`：订单号模糊 + 下单时间区间；`PUT /order` 改状态（2→3→4→5，或 6 取消）。
- `POST /order/submit`：取当前用户购物车 → 计算金额 → 写 `orders` + `order_detail` → 清空购物车。
- `GET /order/userPage`：我的订单（按状态过滤，带明细）。

### 用户端（10.4）
- 验证码登录（Session 存 `user`）、地址簿（列表/默认地址/增删改/设默认）、分类 + 菜品/套餐展示、购物车（同菜品口味合并数量、加减、清空）、下单、我的订单。

## 五、接口一览

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /employee/login、/employee/register、/employee/logout | 登录 / 注册 / 退出 |
| GET | /employee/current | 当前登录员工 |
| POST | /employee/status/{status}?ids= | 员工批量启用 / 停用（1 启用、0 停用；停用全选时自动跳过当前登录账号） |
| GET/POST/PUT/DELETE | /category、/category/page、/category/list | 分类增删改查 |
| GET/POST/PUT/DELETE | /dish、/dish/page、/dish/{id}、/dish/list | 菜品 |
| POST | /dish/status/{status}?ids= | 起售/停售 |
| GET/POST/PUT/DELETE | /setmeal、/setmeal/page、/setmeal/{id}、/setmeal/list | 套餐 |
| POST | /setmeal/status/{status}?ids= | 套餐起售/停售 |
| GET/PUT | /order/page、/order | 订单分页 / 改状态 |
| POST/GET | /order/submit、/order/userPage、/order/detail/{id} | 下单 / 我的订单 |
| POST | /user/sendMsg、/user/login、/user/logout | 用户端登录 |
| GET/PUT/DELETE | /addressBook、/addressBook/list、/addressBook/default | 地址簿 |
| POST/GET/DELETE | /shoppingCart/add、/sub、/list、/clean | 购物车 |
| POST/GET | /common/upload、/common/download | 图片上传 / 下载 |

## 六、已验证（本机实测）

- 注册：新账号注册成功并可登录；重复注册返回「用户名已存在」；密码 <6 位被拦截
- 菜品：新增（带 2 组口味）→ 详情回显口味 → 修改（口味替换）→ 停售 → 删除，全链路通过
- 图片：上传返回文件名，`/common/download` 返回 200；上传目录自动创建
- 套餐：新增（含 2 个菜品/份数）→ 详情回显 → 修改 → 停售 → 删除通过
- 订单：用户加购（同菜品自动累加、套餐可加）→ 减购 → 提交订单（购物车清空、状态 2）→ 管理端接单/派送通过
- 地址：新增 → 设默认（旧默认自动取消）→ 修改 → 删除通过
- 页面：11 个页面均返回 200，浏览器实测无 JS 报错；管理端表格/弹窗、用户端首页/购物车/结算/订单渲染正常

## 七、已知简化与差异

- **支付**：提交订单视为支付成功（状态 2 待接单），未接微信/支付宝。
- **短信**：不接短信网关，验证码打到日志并随响应返回，方便课堂演示。
- **地址**：省市区选择简化为「详细地址」单输入框，表结构仍保留省市区字段。
- **订单详情**：用户端以订单列表 + 明细行展示，未单独做详情页。
- **图片**：演示数据无实拍图，列表用菜品首字占位块，上传后可正常显示。
- **大小写**：MySQL 默认排序规则不区分大小写，`EMP02` 与 `emp02` 会冲突；H2 区分大小写，两者都允许注册。

## 八、常见问题

- **明明账号密码没错，一直提示「登录失败」**：先看控制台启动时那几行 `当前 profile / 实际数据库`。
  `h2` 和 `mysql`（默认）是**两个完全独立的库**，在 MySQL 里注册的账号，用 h2 profile 启动时查不到，就会一路「登录失败」。
  IDEA 里请选不带 `-Dspring.profiles.active=h2` 的那个运行配置；命令行用 `run-mysql.bat`。
- **改成强密码策略后旧账号登不进去**：库里的 `admin/test` 已更新为符合策略的密码（见账号表）；如果你之前自己建过弱密码账号，用 `UPDATE employee SET password=MD5('新密码') WHERE username='...'` 重置，或直接重新注册。
- **注册的账号重启后登录失败**：早期 H2 用的是内存库（`jdbc:h2:mem`），重启即清空。现已改为文件库 `./data/reggie`，重启保留；如需彻底重置删掉 `data` 目录。
- **启动报 `Unsupported class file major version`**：JDK 版本过高，切到 JDK 17（`run-*.bat` 已内置）。
- **`Port 8080 was already in use`**：`netstat -ano | findstr :8080` 找 PID 后 `taskkill /PID <pid> /F`。
- **图片上传报「图片目录创建失败」**：原配置 `D:/reggie/img/` 在部分机器上没有写权限，已改为 `${user.home}/reggie/img/`；如需自定义改 `reggie.path`。
- **早期数据库缺 username 唯一索引**：执行 `db/upgrade_add_unique_username.sql`（可重复执行，会先检测重复数据）。
- **`module java.base does not "opens java.lang.invoke"`**：MyBatis-Plus 在 JDK 17 下的提示，不影响运行。
- **IDEA 中运行**：项目 SDK 选 `ms-17`，语言级别 11；运行配置已预置 `ReggieApplication (h2)` / `(mysql)`。
