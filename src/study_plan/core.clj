(ns study-plan.core
  (:require [study-plan.parser :refer [study-plan-parser]]
            [study-plan.checker :refer [check default-env]]
            [study-plan.interpreter :refer [interpret]]
            [clojure.pprint :refer [pprint]]))

(defn formatar-tempo [minutos]
  (str (quot minutos 60) "h "
       (mod minutos 60) "min"))

(defn exibir-totais [totais]
  (println "  Estudo:"
           (formatar-tempo (:minutos-estudo totais)))

  (println "  Revisao:"
           (formatar-tempo (:minutos-revisao totais)))

  (println "  Pomodoros:" (:pomodoros-total totais))

  (println "  Tempo total:"
           (formatar-tempo (:minutos-total totais))))

(defn exibir-relatorio [resultado]
  (println "\n========================================")
  (println "          STUDY PLAN - RESUMO")
  (println "========================================")

  (doseq [materia (:materias resultado)]

    (println "\nMateria:" (:nome materia))

    (println "Prioridade:"
             (or (:prioridade materia) "Nao definida"))

    (doseq [topico (:topicos materia)]
      (println "\nTopico:" (:nome topico))
      (exibir-totais (:totais topico)))

    (println "\nTotal da materia:")
    (exibir-totais (:totais materia))

    (println "----------------------------------------"))

  (println "\nTOTAL DO PLANEJAMENTO")
  (exibir-totais (:totais resultado))

  (println "========================================"))

(defn -main [& args]
  (if-let [arquivo (first args)]

    (let [programa (slurp arquivo)
          ast (study-plan-parser programa)]

      (if ast

        (let [erros (check ast default-env)]

          (if (empty? erros)

            (do
              (println "Programa valido!")

              (if (some #{"--ast"} (rest args))
                (pprint ast)
                (exibir-relatorio (interpret ast))))

            (do
              (println "Erros semanticos:")

              (doseq [erro erros]
                (println "-" erro))

              (System/exit 1))))

        (do
          (println "Erro: programa sintaticamente invalido.")
          (System/exit 1))))

    (do
      (println "Uso: clojure -M:run <arquivo> [--ast]")
      (System/exit 1))))