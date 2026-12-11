/* Force reload page on Vaadin Post and Websocket Requests when authentication expires */
(function () {
    window.addEventListener('beforeunload', ev => {
        window.lastBeforeUnload = Date.now();
        console.log('[xa] Detected window unload', window.lastBeforeUnload);
    });
    var origOpen = XMLHttpRequest.prototype.open;
    XMLHttpRequest.prototype.open = function (method, url) {
        if (new URL(document.baseURI).origin === new URL(url, document.baseURI).origin) {
            this.addEventListener('readystatechange', function () {
                if (this.readyState === XMLHttpRequest.HEADERS_RECEIVED
                    && this.status == 401
                    && this.getResponseHeader('X-Force-Reload') != null) {

                    if (window.lastBeforeUnload) {
                        let unloadedMsAgo = Date.now() - window.lastBeforeUnload;
                        if (unloadedMsAgo <= 1000) {
                            console.log(
                                '[xa] Received force reload however page was unloaded recently - Ignoring (navigation to logout likely happening)',
                                unloadedMsAgo,
                                window.lastBeforeUnload);
                            return;
                        }
                    }

                    console.log('[xa] Received force reload', location);
                    location.reload();
                }
            });
        }
        origOpen.apply(this, arguments);
    };
    console.debug('[xa] Installed XHR adapter');
})();
