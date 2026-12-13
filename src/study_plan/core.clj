(ns study-plan.core
  (:require [study-plan.parser :refer [study-plan-parser]]
            [study-plan.combinators :refer [erro?]]
            [study-plan.checker :refer [check default-env]]
            [study-plan.interpreter :refer [interpret]]
            [clojure.pprint :refer [pprint]]
            [clojure.string :as str]))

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

(defn localizar-erro [programa pos]
  (let [anterior (subs programa 0 pos)

        linha (inc
                (count
                  (filter #(= % \newline)
                          anterior)))

        ultima-quebra (.lastIndexOf anterior "\n")

        coluna (- pos ultima-quebra)]

    {:linha linha
     :coluna coluna}))

(defn exibir-erro-sintatico [programa resultado]
  (let [{:keys [erro pos]} resultado

        {:keys [linha coluna]}
        (localizar-erro programa pos)

        linhas (str/split programa #"\r?\n" -1)

        conteudo (nth linhas (dec linha) "")]

    (println "\nErro sintatico:" erro)
    (println "Posicao:" pos)
    (println "Linha:" linha)
    (println "Coluna:" coluna)

    (println)
    (println conteudo)

    (println
      (str
        (apply str (repeat (dec coluna) " "))
        "^"))))

(defn -main [& args]
  (if-let [arquivo (first args)]

    (let [programa (slurp arquivo)
          resultado (study-plan-parser programa)]

      (if (erro? resultado)

        (do
          (exibir-erro-sintatico programa resultado)
          (System/exit 1))

        (let [ast resultado
              erros (check ast default-env)]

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

              (System/exit 1))))))

    (do
      (println "Uso: clojure -M:run <arquivo> [--ast]")
      (System/exit 1))))