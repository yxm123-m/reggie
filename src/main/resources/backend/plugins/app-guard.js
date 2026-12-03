/*
 * 页面守卫：Vue 没加载成功时给出可见提示，避免 v-cloak 一直隐藏导致"白屏"。
 * 判断方式：页面上仍残留 [v-cloak]（说明 Vue 没挂载成功）或 Vue 未定义。
 * 正常加载时什么也不做。
 */
window.addEventListener('load', function () {
    var pendingMount = document.querySelector('[v-cloak]');
    var broken = typeof window.Vue === 'undefined' || pendingMount !== null;
    if (!broken) return;

    var tip = document.createElement('div');
    tip.setAttribute('style', 'position:fixed;left:50%;top:14%;transform:translateX(-50%);z-index:9999;'
        + 'max-width:520px;padding:20px 24px;border-radius:12px;background:#fff;border:1px solid #e6e9ec;'
        + 'box-shadow:0 20px 40px -24px rgba(0,0,0,.35);font:14px/1.9 "PingFang SC","Microsoft YaHei",sans-serif;color:#8a3f33;');
    tip.innerHTML = '<b>页面脚本没有加载成功</b><br>'
        + '1. 先按 <b>Ctrl + Shift + R</b> 强制刷新（多半是缓存问题）<br>'
        + '2. 确认后端已启动：控制台应出现"项目启动成功"<br>'
        + '3. 浏览器直接打开 <code>/backend/plugins/vue/vue.min.js</code> 看是否 404';
    document.body.appendChild(tip);
});
