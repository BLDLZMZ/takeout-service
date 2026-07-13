var BASE_URL = 'http://localhost:8080';
var STORAGE_TOKEN = 'ai_chat_token';
var STORAGE_UID = 'ai_chat_uid';

function parseSSE(text) {
  if (!text) return '';
  var lines = text.split('\n');
  var parts = [];
  for (var i = 0; i < lines.length; i++) {
    var t = lines[i].trim();
    if (t.indexOf('data:') === 0) {
      var d = t.substring(5).trim();
      if (d && d !== '[DONE]') parts.push(d);
    }
  }
  // 清理 markdown 格式符号
  var result = parts.join('');
  result = result.replace(/\*\*|__/g, '');
  result = result.replace(/#{1,6}\s/g, '');
  result = result.replace(/`{1,3}/g, '');
  return result.trim();
}

Page({
  data: {
    isLoggedIn: false,
    isLoggingIn: false,
    messages: [],
    inputText: '',
    loading: false,
    scrollToId: ''
  },

  onLoad: function() {
    var token = wx.getStorageSync(STORAGE_TOKEN);
    if (token) {
      this.setData({ isLoggedIn: true });
      this.loadHistory();
    } else {
      this.autoLogin();
    }
  },

  // ── 自动登录：通过 wx.login 获取 code，调后端换取 token ──
  autoLogin: function() {
    var that = this;
    this.setData({ isLoggingIn: true });

    wx.login({
      success: function(loginRes) {
        if (!loginRes.code) {
          that.setData({ isLoggingIn: false });
          that.addMessage('system', '微信登录失败，请重试');
          return;
        }
        // 用微信 code 换取后端 JWT
        wx.request({
          url: BASE_URL + '/user/user/login',
          method: 'POST',
          data: { code: loginRes.code },
          header: { 'Content-Type': 'application/json' },
          success: function(res) {
            that.setData({ isLoggingIn: false });
            if (res.data && res.data.code === 1 && res.data.data && res.data.data.token) {
              var token = res.data.data.token;
              var uid = res.data.data.id;
              wx.setStorageSync(STORAGE_TOKEN, token);
              wx.setStorageSync(STORAGE_UID, uid);
              that.setData({ isLoggedIn: true });
              that.addMessage('assistant', '您好！我是苍穹小助手~\n\n试试问我：\n• "有什么好吃的"\n• "帮我下单"\n• "查看我的订单"');
              that.loadHistory();
            } else {
              that.addMessage('system', '登录失败，请返回首页重新登录后再进入');
            }
          },
          fail: function() {
            that.setData({ isLoggingIn: false });
            that.addMessage('system', '网络异常，请确认后端服务已启动');
          }
        });
      },
      fail: function() {
        that.setData({ isLoggingIn: false });
        that.addMessage('system', '微信登录失败，请重试');
      }
    });
  },

  // ── 加载历史 ──
  loadHistory: function() {
    var that = this;
    var token = wx.getStorageSync(STORAGE_TOKEN);
    if (!token) return;
    wx.request({
      url: BASE_URL + '/user/ai/history',
      method: 'GET',
      header: { 'authentication': token },
      success: function(res) {
        if (res.data && res.data.code === 1 && res.data.data && res.data.data.length > 0) {
          var msgs = [];
          for (var i = 0; i < res.data.data.length; i++) {
            var item = res.data.data[i];
            msgs.push({ id: 'hist-' + i, role: item.role || 'assistant', content: item.content || '' });
          }
          that.setData({ messages: msgs });
          that.scrollBottom();
        }
      }
    });
  },

  onInput: function(e) {
    this.setData({ inputText: e.detail.value });
  },

  // ── 发送消息 ──
  onSend: function() {
    var that = this;
    var text = this.data.inputText.trim();
    if (!text || this.data.loading) return;

    this.addMessage('user', text);
    this.setData({ inputText: '', loading: true });
    this.scrollBottom();

    var token = wx.getStorageSync(STORAGE_TOKEN);
    wx.request({
      url: BASE_URL + '/user/ai/chat',
      method: 'POST',
      header: { 'Content-Type': 'application/json', 'authentication': token },
      data: { message: text },
      responseType: 'text',
      timeout: 90000,
      success: function(res) {
        that.setData({ loading: false });
        if (res.statusCode === 200 && res.data) {
          var reply = typeof res.data === 'string' ? parseSSE(res.data) : (res.data.content || String(res.data));
          that.addMessage('assistant', reply);
        } else if (res.statusCode === 401) {
          wx.removeStorageSync(STORAGE_TOKEN);
          that.setData({ isLoggedIn: false });
          that.autoLogin();
        } else {
          that.addMessage('system', '响应异常(' + res.statusCode + ')，请稍后重试');
        }
        that.scrollBottom();
      },
      fail: function() {
        that.setData({ loading: false });
        that.addMessage('system', '网络异常，请确认后端服务已启动');
        that.scrollBottom();
      }
    });
  },

  addMessage: function(role, content) {
    this.setData({ messages: this.data.messages.concat([{ id: 'msg-' + Date.now(), role: role, content: content }]) });
  },

  onQuickMsg: function(e) {
    var msg = e.currentTarget.dataset.msg;
    if (msg && !this.data.loading) {
      this.setData({ inputText: msg });
      this.onSend();
    }
  },

  scrollBottom: function() {
    var that = this;
    setTimeout(function() { that.setData({ scrollToId: 'msg-bottom' }); }, 100);
  }
});
