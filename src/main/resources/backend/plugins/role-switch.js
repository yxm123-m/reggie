/*
 * 身份切换器：在「商家后台」与「顾客端」之间一键切换
 *
 * 做法：
 *   1. 自动判断当前在哪一端（看 pathname 是否以 /front/ 开头）
 *   2. 记住每一端最后停留的页面，切回来时直接回到那一页，而不是从头开始
 *   3. 右下角渲染一个悬浮胶囊，当前端高亮，点另一端即可跳转
 *
 * 两端共用一份脚本，任何页面引入一次即可：
 *   <script src="/backend/plugins/role-switch.js"></script>
 */
(function () {
    // 在 iframe 里（例如并排演示页）不渲染，避免同一屏出现多个切换器
    if (window.self !== window.top) {
        return;
    }

    var ADMIN_DEFAULT = '/backend/index.html';
    var FRONT_DEFAULT = '/front/index.html';
    var KEY_ADMIN = 'roleSwitch:lastAdmin';
    var KEY_FRONT = 'roleSwitch:lastFront';
    var SWITCH_PAGE = '/backend/page/switch.html';

    var path = location.pathname;
    var isFront = path.indexOf('/front/') === 0;
    var currentUrl = path + location.search;

    // 刷新时不要用「旧地址」覆盖：登录页/注册页不作为回跳目标
    var rememberable = !/\/login\.html$/.test(path) && !/\/register\.html$/.test(path);
    try {
        if (rememberable) {
            localStorage.setItem(isFront ? KEY_FRONT : KEY_ADMIN, currentUrl);
        }
    } catch (e) {
        /* 隐私模式下 localStorage 可能不可用，忽略即可 */
    }

    var adminUrl = ADMIN_DEFAULT;
    var frontUrl = FRONT_DEFAULT;
    try {
        adminUrl = localStorage.getItem(KEY_ADMIN) || ADMIN_DEFAULT;
        frontUrl = localStorage.getItem(KEY_FRONT) || FRONT_DEFAULT;
    } catch (e) {
        /* 同上 */
    }

    // 防止记录到 iframe 里的并排页面，造成来回跳
    if (adminUrl.indexOf('/page/switch.html') === 0) {
        adminUrl = ADMIN_DEFAULT;
    }

    var style = document.createElement('style');
    style.textContent = ''
        + '.role-switch{position:fixed;right:18px;bottom:22px;z-index:9000;display:flex;align-items:center;gap:3px;'
        + 'padding:4px;border-radius:999px;background:rgba(255,255,255,.94);border:1px solid rgba(16,20,24,.08);'
        + 'box-shadow:0 12px 30px -14px rgba(16,20,24,.5);backdrop-filter:blur(8px);'
        + 'font-family:"PingFang SC","Microsoft YaHei",sans-serif;}'
        + '.role-switch.front-side{bottom:96px;left:calc(50% + 230px - 14px);right:auto;transform:translateX(-100%);}'
        + '@media (max-width:520px){.role-switch.front-side{left:auto;right:12px;transform:none;}}'
        + '.role-switch a{display:inline-flex;align-items:center;gap:5px;padding:8px 13px;border-radius:999px;'
        + 'font-size:12.5px;line-height:1;color:#5a646d;text-decoration:none;white-space:nowrap;transition:all .16s;}'
        + '.role-switch a:hover{background:#f3f4f4;color:#1c2126;}'
        + '.role-switch a.on{background:linear-gradient(135deg,#d9503c,#bd3f2d);color:#fff;'
        + 'box-shadow:0 8px 18px -10px rgba(217,80,60,.9);}'
        + '.role-switch a.on:hover{color:#fff;}'
        + '.role-switch .rs-icon{font-size:13px;line-height:1;}'
        + '.role-switch .rs-split{width:1px;height:18px;background:rgba(16,20,24,.08);margin:0 2px;}';
    document.head.appendChild(style);

    var box = document.createElement('div');
    box.className = 'role-switch' + (isFront ? ' front-side' : '');

    var adminCls = isFront ? '' : ' class="on"';
    var frontCls = isFront ? ' class="on"' : '';

    var html = ''
        + '<a href="' + adminUrl + '"' + adminCls + ' title="商家后台（分类 / 菜品 / 套餐 / 订单）">'
        + '<span class="rs-icon">🛠</span>商家后台</a>'
        + '<a href="' + frontUrl + '"' + frontCls + ' title="顾客端（点餐 / 购物车 / 我的订单）">'
        + '<span class="rs-icon">🍽</span>顾客端</a>';

    if (!isFront) {
        html += '<span class="rs-split"></span>'
            + '<a href="' + SWITCH_PAGE + '" title="同屏查看商家后台与顾客端，便于演示下单流程">'
            + '<span class="rs-icon">⧉</span>并排</a>';
    }

    box.innerHTML = html;
    document.body.appendChild(box);

    // 顾客端点「商家后台」时，如果后台未登录，提示一下，避免以为是页面坏了
    box.querySelectorAll('a').forEach(function (a) {
        a.addEventListener('click', function () {
            if (isFront && a.getAttribute('href') === adminUrl) {
                // 交给后台页自己判断登录态并跳转登录页即可
                return true;
            }
        });
    });
})();
