(ns study-plan.core
  (:require [study-plan.parser :refer [study-plan-parser]]
            [study-plan.checker :refer [check default-env]]
            [clojure.pprint :refer [pprint]]))

(defn -main [& args]
  (if-let [arquivo (first args)]

    (let [programa (slurp arquivo)
          ast (study-plan-parser programa)]

      (if ast

        (let [erros (check ast default-env)]

          (if (empty? erros)
            (do
              (println "Programa valido!")
              (pprint ast))

            (do
              (println "Erros semanticos:")

              (doseq [erro erros]
                (println "-" erro))

              (System/exit 1))))

        (do
          (println "Erro: programa sintaticamente invalido.")
          (System/exit 1))))

    (do
      (println "Uso: clojure -M:run <arquivo>")
      (System/exit 1))))