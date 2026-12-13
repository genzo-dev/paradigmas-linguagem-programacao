(ns study-plan.test-runner
  (:require [clojure.test :refer [run-tests]]
            [study-plan.combinators-test]
            [study-plan.parser-test]
            [study-plan.checker-test]
            [study-plan.interpreter-test]
            [study-plan.errors-test]))


;; Executa todas as suítes de testes da Study Plan.
(defn -main [& _]
  (let [resultado
        (run-tests
          'study-plan.combinators-test
          'study-plan.parser-test
          'study-plan.checker-test
          'study-plan.interpreter-test
          'study-plan.errors-test)]

    (when (pos? (+ (:fail resultado)
                   (:error resultado)))
      (System/exit 1))))