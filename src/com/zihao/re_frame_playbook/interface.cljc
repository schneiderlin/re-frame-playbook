(ns com.zihao.re-frame-playbook.interface
  "Scene declarations and routes on both platforms; Catalog and Stage in browsers."
  (:require
   [com.zihao.re-frame-playbook.model :as model]
   [com.zihao.re-frame-playbook.route :as route]
   #?(:cljs [com.zihao.re-frame-playbook.shell :as shell])))

(defn scene-id
  "Builds the conventional stable scene id of one module state.

  Parameters:
  - `app-ns` — app namespace segment, keyword or string, e.g. `:knowledge-base`.
  - `module-id` — module segment, keyword or string, e.g. `:deck-list`.
  - `state-id` — state segment, keyword or string, e.g. `:empty`.

  Returns: keyword of the form `<app-ns>.ui.<module-id>/<state-id>` with `_` replaced by `-` and
  illegal characters replaced by `-`.

  Throws `ex-info` when any segment normalizes to blank."
  [app-ns module-id state-id]
  (model/scene-id app-ns module-id state-id))

(defn normalize-scene
  "Validates one Scene declaration and fills its optional keys.

  Parameters:
  - `scene` — Scene declaration map:
    - `:id` — required; keyword scene id.
    - `:component` — required; registered view id (a keyword) rendering the Scene.
    - `:title` — optional string or localized string map; defaults to a humanized `:id`.
    - `:args` — optional props map passed to the view; defaults to `{}`.
    - `:initial-events` — optional event vectors dispatched when the Scene frame is created;
      defaults to `[]`.
    - `:tags` — optional tag collection; defaults to `#{}`.
    - `:scope` — optional `:element`, `:component`, or `:page`; defaults to `:component`.
    - `:doc` — optional prose description used by Catalog search.

  Returns: the Scene with defaults applied.

  Throws `ex-info` when `:id` or `:component` is not a keyword, when the declaration contains
  functions, or when `:scope` is not one of the three accepted values."
  [scene]
  (model/normalize-scene scene))

(defn normalize-tool
  "Validates one host-supplied Catalog tool destination.

  Parameters:
  - `tool` — tool declaration map:
    - `:id` — required; keyword tool id.
    - `:title` — required; string or localized string map (keyword locale -> string).
    - `:component` — required; registered view id (a keyword) rendering the tool.
    - `:args` — optional props map passed to the view; defaults to `{}`.

  Returns: the tool with `:args` defaulted.

  Throws `ex-info` when `:id`/`:component` is not a keyword, when `:title` is neither a string nor
  a localized string map, or when the declaration contains functions."
  [tool]
  (model/normalize-tool tool))

(defn module-scenes
  "Expands one module declaration into flat, independently addressable Scenes.

  Parameters:
  - `module` — module declaration map:
    - `:app-ns` — app namespace segment used by `scene-id`.
    - `:module-id` — module segment used by `scene-id`.
    - `:component` — registered view id every Scene of the module renders.
    - `:title` — optional module title; each Scene title becomes `<module title> · <state label>`.
    - `:tags` — optional tags applied to every Scene.
    - `:scope` — optional scope applied to every Scene.
    - `:states` — sequence of `[state-id args]` or `[state-id args scene-options]` entries, where
      `scene-options` overrides any generated Scene key.

  Returns: vector of normalized Scene maps, one per state, in declaration order."
  [module]
  (model/module-scenes module))

(defn catalog-scenes
  "Assembles Scene declarations from one or more modules into a stable Catalog.

  Parameters:
  - `module-scenes` — the vararg list (zero or more) of module Scene vectors, forwarded as-is (see
    `module-scenes`).

  Returns: duplicate-free vector of normalized Scenes ordered by scene id; a later declaration of
  the same `:id` wins."
  [& module-scenes]
  (apply model/catalog-scenes module-scenes))

(defn catalog-tools
  "Assembles tool destinations into a stable Catalog.

  Parameters:
  - `tools` — sequence of tool declarations (see `normalize-tool`).

  Returns: duplicate-free vector of normalized tools ordered by tool id; a later declaration of the
  same `:id` wins.

  Throws `ex-info` for an invalid declaration, as described on `normalize-tool`."
  [tools]
  (model/catalog-tools tools))

(defn find-scene
  "Looks up one Scene in a Catalog.

  Parameters:
  - `scenes` — Catalog Scene vector.
  - `scene-id` — keyword scene id to find.

  Returns: the Scene map with that `:id`, or nil."
  [scenes scene-id]
  (model/find-scene scenes scene-id))

(defn find-tool
  "Looks up one tool destination in a Catalog.

  Parameters:
  - `tools` — Catalog tool vector.
  - `tool-id` — keyword tool id to find.

  Returns: the tool map with that `:id`, or nil."
  [tools tool-id]
  (model/find-tool tools tool-id))

(defn filter-scenes
  "Filters a Catalog by free text, scope, and tag.

  Parameters:
  - `scenes` — Catalog Scene vector.
  - `filters` — filter criteria:
    - `:query` — optional case-insensitive text matched against scene id, title, doc, and tags;
      blank or absent matches everything.
    - `:scope` — optional `:element`, `:component`, or `:page`; nil matches every scope.
    - `:tag` — optional tag the Scene must carry; nil matches every Scene.

  Returns: vector of the matching Scenes in input order."
  [scenes filters]
  (model/filter-scenes scenes filters))

(defn playbook-hash?
  "Tests whether a location hash addresses the Web Playbook.

  Parameters:
  - `hash` — location hash such as `\"#/playbook?scene=...\"`; nil is treated as empty.

  Returns: true for `#/playbook` and any `#/playbook/...` or `#/playbook?...` location, false
  otherwise."
  [hash]
  (route/playbook-hash? hash))

(defn match-hash
  "Parses a Playbook location hash into a Playbook route.

  Parameters:
  - `hash` — location hash to parse.

  Returns: route map `{:surface :playbook :path <path> :scene-id <keyword-or-nil>}` plus
  `:tool-id` when the hash carries a `tool` query parameter, which also clears `:scene-id`; nil when
  the hash is not a Playbook location."
  [hash]
  (route/match-hash hash))

(defn href
  "Builds the Playbook location hash.

  Parameters:
  - `scene-id` — optional scene id; when present it is URL-encoded into `?scene=`.

  Returns: `\"#/playbook\"`, or `\"#/playbook?scene=<scene-id>\"`."
  ([]
   (route/href))
  ([scene-id]
   (route/href scene-id)))

(defn tool-href
  "Builds the Playbook location hash for a Catalog tool destination.

  Parameters:
  - `tool-id` — tool id, keyword or string; keywords lose their leading `:`.

  Returns: `\"#/playbook?tool=<tool-id>\"`, or the bare `\"#/playbook\"` when `tool-id` is nil."
  [tool-id]
  (route/tool-href tool-id))

#?(:cljs
   (defn current-hash
     "Returns the current browser location hash.

     Returns: `window.location.hash`, or the empty string when the location has no hash."
     []
     (shell/current-hash)))

#?(:cljs
   (defn catalog
     "Builds the Web Playbook shell component: Catalog, toolbar, and isolated Scene stage.

     Parameters:
     - `catalog-options` — shell options:
       - `:embedded?` — render the shell without its own page chrome when true.
       - `:scenes` — optional deref-able (atom or reaction) of Scene declarations; defaults to an
         empty source, and the shell re-reads it on every render.
       - `:tools` — optional deref-able of tool declarations; defaults to an empty source.

     Returns: a Reagent component-class value to mount, not a rendered element."
     ([] (catalog {}))
     ([catalog-options]
      (shell/catalog-shell catalog-options))))

#?(:cljs
   (defn mount!
     "Mounts the Playbook shell as the whole surface at `dom-node`.

     Parameters:
     - `dom-node` — DOM element the Playbook renders into.
     - `mount-options` — optional host-owned deref-ables: `:scenes`, `:tools`, and `:embedded?` (see
       `catalog`).

     Returns: the Reagent root used for the mount; later calls reuse the root created by the first
     mount."
     ([dom-node]
      (shell/mount! dom-node))
     ([dom-node mount-options]
      (shell/mount! dom-node mount-options))))

#?(:cljs
   (defn unmount!
     "Unmounts the Playbook root mounted by `mount!` and forgets it.

     Returns: nil; the Playbook can be mounted again afterwards."
     []
     (shell/unmount!)))
