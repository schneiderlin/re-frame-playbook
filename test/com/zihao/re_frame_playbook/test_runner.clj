(ns com.zihao.re-frame-playbook.test-runner
  (:require [clojure.test :as test]
            [com.zihao.re-frame-playbook.model-test]
            [com.zihao.re-frame-playbook.route-test]))

(defn -main [& _]
  (let [result (test/run-tests 'com.zihao.re-frame-playbook.model-test
                               'com.zihao.re-frame-playbook.route-test)]
    (when-not (test/successful? result)
      (System/exit 1))))
