/**
 * Copyright 2018 Google Inc. All Rights Reserved.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// If the loader is already loaded, just stop.
if (!self.define) {
  let registry = {};

  // Used for `eval` and `importScripts` where we can't get script URL by other means.
  // In both cases, it's safe to use a global var because those functions are synchronous.
  let nextDefineUri;

  const singleRequire = (uri, parentUri) => {
    uri = new URL(uri + ".js", parentUri).href;
    return registry[uri] || (
      
        new Promise(resolve => {
          if ("document" in self) {
            const script = document.createElement("script");
            script.src = uri;
            script.onload = resolve;
            document.head.appendChild(script);
          } else {
            nextDefineUri = uri;
            importScripts(uri);
            resolve();
          }
        })
      
      .then(() => {
        let promise = registry[uri];
        if (!promise) {
          throw new Error(`Module ${uri} didn’t register its module`);
        }
        return promise;
      })
    );
  };

  self.define = (depsNames, factory) => {
    const uri = nextDefineUri || ("document" in self ? document.currentScript.src : "") || location.href;
    if (registry[uri]) {
      // Module is already loading or loaded.
      return;
    }
    let exports = {};
    const require = depUri => singleRequire(depUri, uri);
    const specialDeps = {
      module: { uri },
      exports,
      require
    };
    registry[uri] = Promise.all(depsNames.map(
      depName => specialDeps[depName] || require(depName)
    )).then(deps => {
      factory(...deps);
      return exports;
    });
  };
}
define(['./workbox-7e5eb42b'], (function (workbox) { 'use strict';

  self.skipWaiting();
  workbox.clientsClaim();
  /**
   * The precacheAndRoute() method efficiently caches and responds to
   * requests for URLs in the manifest.
   * See https://goo.gl/S9QRab
   */
  workbox.precacheAndRoute([{
    "url": "pwa-maskable-512x512.png",
    "revision": "a6148a2e6158d75ac04402f5f4bf8534"
  }, {
    "url": "pwa-512x512.png",
    "revision": "697ca26878ff1b1b9d1218503b24d85f"
  }, {
    "url": "pwa-192x192.png",
    "revision": "5956a5cc885c1109667716972aa9114f"
  }, {
    "url": "privacy.html",
    "revision": "d720941caffef26c284df451589aaef5"
  }, {
    "url": "index.html",
    "revision": "854b79c552820e3032d00ee1dfe07842"
  }, {
    "url": "favicon.png",
    "revision": "4f9b57881de05960586616807261202d"
  }, {
    "url": "apple-touch-icon.png",
    "revision": "78a5ee97e500ec764f2143205e578a20"
  }, {
    "url": "src/assets/images/world_peekaboo_1798627963806.jpg",
    "revision": "f0e1f3a5c461ec55f46c99e86143b107"
  }, {
    "url": "src/assets/images/world_counting_1798627964463.jpg",
    "revision": "e533039477a29f39a87a09a36f95cb7e"
  }, {
    "url": "src/assets/images/world_colors_1798627963525.jpg",
    "revision": "94bf68dd6d39a8499ef56a129b4ec8a8"
  }, {
    "url": "src/assets/images/world_animals_1798627964117.jpg",
    "revision": "a36bbdb6b4198d9cd4547e1e3e8c412e"
  }, {
    "url": "src/assets/images/world_alphabet_1798629259198.jpg",
    "revision": "eaeaba59ac4d5c1b97cc8c81f560d221"
  }, {
    "url": "src/assets/images/tinysprout_icon_1798627962158.jpg",
    "revision": "6071ba576fa70eca3b13e9b37adf53a8"
  }, {
    "url": "assets/world_peekaboo_1798627963806-C1jv7IBL.jpg",
    "revision": null
  }, {
    "url": "assets/world_counting_1798627964463-C0TPZuOI.jpg",
    "revision": null
  }, {
    "url": "assets/world_colors_1798627963525-D7rsKOQT.jpg",
    "revision": null
  }, {
    "url": "assets/world_animals_1798627964117-DyuXDM3Z.jpg",
    "revision": null
  }, {
    "url": "assets/world_alphabet_1798629259198-DY6foPF-.jpg",
    "revision": null
  }, {
    "url": "assets/workbox-window.prod.es5-XocebZZQ.js",
    "revision": null
  }, {
    "url": "assets/tinysprout_icon_1798627962158-CWfK9O75.jpg",
    "revision": null
  }, {
    "url": "assets/jetbrains-mono-latin-500-normal-CarSPyk1.woff2",
    "revision": null
  }, {
    "url": "assets/jetbrains-mono-latin-400-normal-CHSsXxVr.woff2",
    "revision": null
  }, {
    "url": "assets/index-IVjasyrr.css",
    "revision": null
  }, {
    "url": "assets/index-D_IrZY8S.js",
    "revision": null
  }, {
    "url": "assets/dm-sans-latin-700-normal-Biq6W294.woff2",
    "revision": null
  }, {
    "url": "assets/dm-sans-latin-600-normal-BnKWiHuZ.woff2",
    "revision": null
  }, {
    "url": "assets/dm-sans-latin-500-normal-CTrDHszE.woff2",
    "revision": null
  }, {
    "url": "assets/dm-sans-latin-400-normal-CoD0I6SV.woff2",
    "revision": null
  }, {
    "url": "assets/bricolage-grotesque-latin-700-normal-DMwPNzNo.woff2",
    "revision": null
  }, {
    "url": "assets/bricolage-grotesque-latin-600-normal-CKKgWZa0.woff2",
    "revision": null
  }, {
    "url": "assets/bricolage-grotesque-latin-500-normal-CVwDC9DG.woff2",
    "revision": null
  }, {
    "url": "apple-touch-icon.png",
    "revision": "78a5ee97e500ec764f2143205e578a20"
  }, {
    "url": "favicon.png",
    "revision": "4f9b57881de05960586616807261202d"
  }, {
    "url": "privacy.html",
    "revision": "d720941caffef26c284df451589aaef5"
  }, {
    "url": "pwa-192x192.png",
    "revision": "5956a5cc885c1109667716972aa9114f"
  }, {
    "url": "pwa-512x512.png",
    "revision": "697ca26878ff1b1b9d1218503b24d85f"
  }, {
    "url": "pwa-maskable-512x512.png",
    "revision": "a6148a2e6158d75ac04402f5f4bf8534"
  }, {
    "url": "manifest.webmanifest",
    "revision": "6a57ef977480924a0a942c781ca52bd4"
  }], {});
  workbox.cleanupOutdatedCaches();
  workbox.registerRoute(new workbox.NavigationRoute(workbox.createHandlerBoundToURL("index.html"), {
    denylist: [/^\/api\//]
  }));

}));
