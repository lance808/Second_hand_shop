// 校园二手交易平台 - 公共工具函数

// 检查登录状态
function isLoggedIn() {
  return !!localStorage.getItem('token');
}

// Toast 提示
function showToast(msg, type = 'success') {
  const t = document.createElement('div');
  t.className = 'toast toast-' + type;
  t.textContent = msg;
  document.body.appendChild(t);
  setTimeout(() => t.remove(), 2000);
}

// 获取 emoji 分类图标
function getCategoryEmoji(catId) {
  const map = { 1: '📱', 2: '📚', 3: '🏠', 4: '👗', 5: '⚽', 6: '🎸' };
  return map[catId] || '📦';
}

// 获取成色文字
function getConditionText(c) {
  const map = { 1: '全新', 2: '几乎全新', 3: '轻微使用', 4: '明显使用' };
  return map[c] || '未知';
}

// 获取订单状态文字和样式
function getOrderStatus(status) {
  const map = {
    0: { text: '待付款', cls: 'status-0' },
    1: { text: '已付款', cls: 'status-1' },
    2: { text: '已发货', cls: 'status-2' },
    3: { text: '已完成', cls: 'status-3' },
    4: { text: '已取消', cls: 'status-4' },
  };
  return map[status] || { text: '未知', cls: '' };
}

// 获取 URL 参数
function getParam(name) {
  return new URLSearchParams(window.location.search).get(name);
}

// 格式化价格
function formatPrice(p) {
  return Number(p).toFixed(2);
}

// 用户头像缩写
function getAvatarLetter(name) {
  return (name || '?')[0];
}

// 商品占位图
function getProductImage(title, id) {
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(title + ' product photo')}&image_size=square`;
}

// 生成随机浏览量
function randomViews() {
  return Math.floor(Math.random() * 500) + 10;
}

// 渲染底部 TabBar
function renderTabBar(active) {
  return `
    <nav class="tab-bar">
      <a class="tab-item ${active === 'home' ? 'active' : ''}" href="/index.html">
        <span class="tab-icon">🏠</span>首页
      </a>
      <a class="tab-item ${active === 'publish' ? 'active' : ''}" href="/publish.html">
        <span class="tab-icon">➕</span>发布
      </a>
      <a class="tab-item ${active === 'cart' ? 'active' : ''}" href="/cart.html">
        <span class="tab-icon">🛒</span>购物车
      </a>
      <a class="tab-item ${active === 'orders' ? 'active' : ''}" href="/orders.html">
        <span class="tab-icon">📋</span>订单
      </a>
      <a class="tab-item ${active === 'profile' ? 'active' : ''}" href="/profile.html">
        <span class="tab-icon">👤</span>我的
      </a>
    </nav>
  `;
}

// 跳转登录（记录当前页面用于回跳）
function requireLogin() {
  const current = encodeURIComponent(window.location.href);
  window.location.href = '/login.html?redirect=' + current;
}

// 退出登录
function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  window.location.href = '/login.html';
}

// 检查登录并执行回调，未登录则跳转
function withAuth(callback) {
  if (!isLoggedIn()) {
    requireLogin();
    return;
  }
  callback();
}

// 用户下拉菜单 —— 点击切换，点击外部关闭
document.addEventListener('click', function(e) {
  var dropdown = document.querySelector('.user-dropdown');
  if (!dropdown) return;
  var nameEl = dropdown.querySelector('.user-name');
  if (nameEl && nameEl.contains(e.target)) {
    dropdown.classList.toggle('open');
    e.stopPropagation();
  } else if (!dropdown.contains(e.target)) {
    dropdown.classList.remove('open');
  }
});
