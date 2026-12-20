(ns com.zihao.re-frame-playbook.route-test
  (:require
   [clojure.test :refer [deftest is]]
   [com.zihao.re-frame-playbook.interface :as pb]))

(deftest playbook-route-round-trips-scene-id
  (let [scene-id :telegram-automation.ui.contacts/default]
    (is (= {:surface :playbook
            :path "playbook"
            :scene-id scene-id}
           (pb/match-hash (pb/href scene-id))))))

(deftest playbook-route-round-trips-tool-id
  (is (= {:surface :playbook
          :path "playbook"
          :scene-id nil
          :tool-id :design-system}
         (pb/match-hash (pb/tool-href :design-system))))
  (is (= "#/playbook?tool=design-system"
         (pb/tool-href :design-system))))

(deftest tool-selection-wins-over-conflicting-scene-query
  (is (= {:surface :playbook
          :path "playbook"
          :scene-id nil
          :tool-id :design-system}
         (pb/match-hash
          "#/playbook?scene=demo%2Fdefault&tool=design-system"))))

(deftest unrelated-routes-do-not-match
  (is (false? (pb/playbook-hash? "#/playbookish")))
  (is (nil? (pb/match-hash "#/sessions"))))
