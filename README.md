# re-frame-playbook

Preview registered re-frame2 views in isolation. Each selected Scene gets a
fresh frame that is destroyed on unmount. The host owns fixtures, view
registration and startup. No component library or application backend is required.

## Install

```sh
git submodule add https://github.com/schneiderlin/re-frame-playbook.git components/re-frame-playbook
```

Add `com.zihao/re-frame-playbook {:local/root "components/re-frame-playbook"}`
to `:deps`, or use `{:git/url "https://github.com/schneiderlin/re-frame-playbook.git"
:git/sha "<full commit SHA>"}` instead of `:local/root`. The library pins re-frame2
core and its Reagent adapter together. Install React and React DOM in the host
(tested with 19.2.4). Serve `resources/public` from the classpath and load
`/re-frame-playbook/playbook.css` in the page.

## Mount a catalog

```clojure
(ns demo.preview
  (:require [com.zihao.re-frame-playbook.interface :as pb]
            [reagent.core :as r]))

;; Register :demo/inbox in the host before mounting.
(defonce scenes
  (r/atom (pb/catalog-scenes
           (pb/module-scenes {:app-ns "demo" :module-id :inbox
                              :component :demo/inbox
                              :states [[:empty {:items []}]
                                       [:one {:items ["Hello"]}]]}))))

(defn start! [node start-product!]
  (if (pb/playbook-hash? (pb/current-hash))
    (pb/mount! node {:scenes scenes})
    (start-product!)))
```

Open `#/playbook?scene=demo.ui.inbox/empty`. The registered view receives
the Scene's args map. Keep declarations data-only. Updating the atom refreshes
the catalog and `globalThis.__reFrame2Playbook` without restarting the host.
Use `[pb/catalog {:embedded? true :scenes scenes}]` inside an existing Reagent
tree, or `pb/unmount!` to tear down a standalone mount.

## Development

Run `clojure -M:test` for the catalog and route tests. Run `npm ci` and
`npm run check:cljs` to compile the browser interface in isolation.
