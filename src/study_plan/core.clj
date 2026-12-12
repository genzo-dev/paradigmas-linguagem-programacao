(ns study-plan.core
  (:require [study-plan.parser :refer [study-plan-parser]]
            [clojure.pprint :refer [pprint]]))

(defn -main [& args]
  (if-let [arquivo (first args)]

    (let [programa (slurp arquivo)
          ast (study-plan-parser programa)]

      (if ast
        (pprint ast)
        (do
          (println "Erro: programa sintaticamente invalido.")
          (System/exit 1))))

    (do
      (println "Uso: clojure -M:run <arquivo>")
      (System/exit 1))))