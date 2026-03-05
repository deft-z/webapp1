// Service Worker 版本
const CACHE_VERSION = 'order-system-v1';

// 动态获取上下文路径
const getContextPath = () => {
    return self.registration.scope.replace(self.location.origin, '').replace(/\/$/, '');
};

// 需要缓存的静态资源（使用相对路径）
const getStaticCacheUrls = () => {
    const contextPath = getContextPath();
    return [
        `${contextPath}/css/login.css`,
        `${contextPath}/css/register.css`,
        `${contextPath}/css/common.css`
    ];
};

// 安装事件 - 缓存静态资源
self.addEventListener('install', event => {
    console.log('Service Worker 安装中...');
    event.waitUntil(
        caches.open(CACHE_VERSION)
            .then(cache => {
                console.log('缓存静态资源');
                // 单独缓存每个资源，忽略失败的资源
                const urls = getStaticCacheUrls();
                return Promise.all(
                    urls.map(url =>
                        cache.add(url).catch(err => {
                            console.warn('缓存失败:', url, err);
                            return Promise.resolve();
                        })
                    )
                );
            })
            .then(() => self.skipWaiting())
    );
});

// 激活事件 - 清理旧缓存
self.addEventListener('activate', event => {
    console.log('Service Worker 激活中...');
    event.waitUntil(
        caches.keys()
            .then(cacheNames => {
                return Promise.all(
                    cacheNames.map(cacheName => {
                        if (cacheName !== CACHE_VERSION) {
                            console.log('删除旧缓存:', cacheName);
                            return caches.delete(cacheName);
                        }
                    })
                );
            })
            .then(() => self.clients.claim())
    );
});

// 拦截请求事件 - 缓存策略
self.addEventListener('fetch', event => {
    const { request } = event;
    const url = new URL(request.url);

    // 只处理同源请求
    if (url.origin !== location.origin) {
        return;
    }

    // 只处理GET请求，POST请求直接转发到网络
    if (request.method !== 'GET') {
        event.respondWith(fetch(request));
        return;
    }

    // 对于登录、注册、购物车、订单、用户资料等高度动态页面，直接转发到网络，不进行缓存处理
    if (request.url.includes('login') || request.url.includes('register') ||
        request.url.includes('/shopping/') || request.url.includes('/cart') ||
        request.url.includes('/order') || request.url.includes('/user/') ||
        request.url.includes('/profile') || request.url.includes('/edit')|| request.url.includes('/products')) {
        event.respondWith(
            fetch(request)
                .catch(() => {
                    if (request.headers.get('Accept').includes('application/json')) {
                        return new Response(
                            JSON.stringify({ error: '网络连接失败' }),
                            { headers: { 'Content-Type': 'application/json' }, status: 503 }
                        );
                    }
                    // 如果是页面请求失败且无法获取，可以根据需要返回离线页
                    return caches.match('/Order/offline.html');
                })
        );
        return;
    }

    // 对于静态资源，使用缓存优先策略
    event.respondWith(
        caches.match(request)
            .then(cachedResponse => {
                if (cachedResponse) {
                    // 返回缓存的资源，同时在后台更新缓存
                    fetch(request).then(response => {
                        if (response && response.status === 200) {
                            caches.open(CACHE_VERSION).then(cache => {
                                cache.put(request, response);
                            });
                        }
                    });
                    return cachedResponse;
                }

                // 如果缓存中没有，从网络获取
                return fetch(request)
                    .then(response => {
                        // 检查响应是否有效
                        if (!response || response.status !== 200 || response.type === 'error') {
                            return response;
                        }

                        // 克隆响应并缓存
                        const responseToCache = response.clone();
                        caches.open(CACHE_VERSION)
                            .then(cache => {
                                cache.put(request, responseToCache);
                            });

                        return response;
                    })
                    .catch(() => {
                        // 网络请求失败，返回离线页面
                        return caches.match('/Order/offline.html');
                    });
            })
    );
});

// 监听消息事件
self.addEventListener('message', event => {
    if (event.data.action === 'skipWaiting') {
        self.skipWaiting();
    }
});