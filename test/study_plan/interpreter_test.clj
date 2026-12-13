(ns study-plan.interpreter-test
  (:require [clojure.test :refer [deftest is]]
            [study-plan.interpreter :refer :all]
            [study-plan.parser :refer [study-plan-parser]]))

(deftest teste-interpret-estudo
  (let [resultado
        (interpret-acao
          {:tipo :acao
           :acao "Estudar"
           :quantidade 3
           :unidade "Pomodoros"})]

    (is (= 3 (:pomodoros-estudo resultado)))
    (is (= 75 (:minutos-estudo resultado)))
    (is (= 0 (:minutos-revisao resultado)))
    (is (= 75 (:minutos-total resultado)))))

(deftest teste-interpret-revisao
  (let [resultado
        (interpret-acao
          {:tipo :acao
           :acao "Revisar"
           :quantidade 1
           :unidade "Pomodoro"})]

    (is (= 1 (:pomodoros-revisao resultado)))
    (is (= 25 (:minutos-revisao resultado)))
    (is (= 0 (:minutos-estudo resultado)))
    (is (= 25 (:minutos-total resultado)))))

(deftest teste-somar-totais
  (is (= {:pomodoros-estudo 3
          :pomodoros-revisao 1
          :pomodoros-total 4
          :minutos-estudo 75
          :minutos-revisao 25
          :minutos-total 100}

         (somar-totais
           [(interpret-acao
              {:acao "Estudar" :quantidade 3})

            (interpret-acao
              {:acao "Revisar" :quantidade 1})])))

  (is (= totais-iniciais (somar-totais []))))

(deftest teste-interpret-topico
  (let [resultado
        (interpret-topico
          {:nome "Recursividade"
           :acoes
           [{:acao "Estudar" :quantidade 3}
            {:acao "Revisar" :quantidade 1}]})]

    (is (= "Recursividade" (:nome resultado)))
    (is (= 4 (get-in resultado [:totais :pomodoros-total])))
    (is (= 100 (get-in resultado [:totais :minutos-total])))))

(deftest teste-interpret-materia
  (let [resultado
        (interpret-materia
          {:nome "Programacao"
           :prioridade "Alta"
           :topicos
           [{:nome "Recursividade"
             :acoes [{:acao "Estudar" :quantidade 3}]}

            {:nome "Programacao Funcional"
             :acoes [{:acao "Estudar" :quantidade 4}]}]})]

    (is (= "Programacao" (:nome resultado)))
    (is (= "Alta" (:prioridade resultado)))
    (is (= 2 (count (:topicos resultado))))
    (is (= 175 (get-in resultado [:totais :minutos-total])))))

(deftest teste-interpret-programa
  (let [ast
        (study-plan-parser
          "Materia \"Programacao\" {
             Prioridade: Alta;

             Topico \"Recursividade\" {
               Estudar: 3 Pomodoros;
               Revisar: 1 Pomodoro;
             }

             Topico \"Programacao Funcional\" {
               Estudar: 4 Pomodoros;
             }
           }

           Materia \"Banco de Dados\" {
             Prioridade: Media;

             Topico \"SQL\" {
               Estudar: 2 Pomodoros;
               Revisar: 1 Pomodoro;
             }
           }")

        resultado (interpret ast)]

    (is (= 2 (count (:materias resultado))))
    (is (= 9 (get-in resultado [:totais :pomodoros-estudo])))
    (is (= 2 (get-in resultado [:totais :pomodoros-revisao])))
    (is (= 11 (get-in resultado [:totais :pomodoros-total])))
    (is (= 225 (get-in resultado [:totais :minutos-estudo])))
    (is (= 50 (get-in resultado [:totais :minutos-revisao])))
    (is (= 275 (get-in resultado [:totais :minutos-total])))))