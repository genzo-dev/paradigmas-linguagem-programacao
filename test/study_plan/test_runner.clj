(ns study-plan.test-runner
  (:require [clojure.test :refer [run-tests]]
            [study-plan.combinators-test]
            [study-plan.parser-test]
            [study-plan.checker-test]
            [study-plan.interpreter-test]))


;; Executa todas as suites de testes do projeto.
(defn -main [& _]
  (let [resultado
        (run-tests
          'study-plan.combinators-test
          'study-plan.parser-test
          'study-plan.checker-test
          'study-plan.interpreter-test)]

    (when (pos? (+ (:fail resultado)
                   (:error resultado)))
      (System/exit 1))))