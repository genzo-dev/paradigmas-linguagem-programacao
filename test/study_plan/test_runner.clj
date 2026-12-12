(ns study-plan.test-runner
  (:require [clojure.test :refer [run-tests]]
            [study-plan.combinators-test]
            [study-plan.parser-test]))

(defn -main [& _]
  (let [resultado
        (run-tests
          'study-plan.combinators-test
          'study-plan.parser-test)]

    (when (pos? (+ (:fail resultado)
                   (:error resultado)))
      (System/exit 1))))