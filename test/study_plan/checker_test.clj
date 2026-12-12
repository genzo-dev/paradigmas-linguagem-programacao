(ns study-plan.checker-test
  (:require [clojure.test :refer [deftest is testing]]
            [study-plan.checker :refer :all]
            [study-plan.parser :refer [study-plan-parser]]))

(deftest teste-nome-valido
  (is (nome-valido? "Programacao"))
  (is (not (nome-valido? "")))
  (is (not (nome-valido? "   ")))
  (is (not (nome-valido? 123)))
  (is (not (nome-valido? nil))))

(deftest teste-quantidade-valida
  (is (quantidade-valida? 1))
  (is (quantidade-valida? 5))
  (is (not (quantidade-valida? 0)))
  (is (not (quantidade-valida? -1)))
  (is (not (quantidade-valida? 2.5)))
  (is (not (quantidade-valida? "3"))))

(deftest teste-unidade-compativel
  (is (unidade-compativel? 1 "Pomodoro"))
  (is (unidade-compativel? 3 "Pomodoros"))
  (is (not (unidade-compativel? 1 "Pomodoros")))
  (is (not (unidade-compativel? 3 "Pomodoro"))))

(deftest teste-check-acao
  (let [acao {:tipo :acao
              :acao "Estudar"
              :quantidade 3
              :unidade "Pomodoros"}]

    (is (empty? (check acao default-env)))

    (is (= 1 (count
               (check (assoc acao :quantidade 0)
                      default-env))))

    (is (= 1 (count
               (check (assoc acao :acao "Ler")
                      default-env))))

    (is (= 1 (count
               (check (assoc acao :unidade "Horas")
                      default-env))))

    (is (= 1 (count
               (check (assoc acao :unidade "Pomodoro")
                      default-env))))

    (is (= 3 (count
               (check
                 (assoc acao
                        :acao "Ler"
                        :quantidade 0
                        :unidade "Horas")
                 default-env))))))

(deftest teste-check-topico
  (let [topico {:tipo :topico
                :nome "Recursividade"
                :acoes [{:tipo :acao
                         :acao "Estudar"
                         :quantidade 3
                         :unidade "Pomodoros"}]}]

    (is (empty? (check topico default-env)))

    (is (= 1 (count
               (check (assoc topico :nome "")
                      default-env))))

    (is (= 1 (count
               (check (assoc topico :acoes [])
                      default-env))))))

(deftest teste-check-materia
  (let [materia {:tipo :materia
                 :nome "Programacao"
                 :prioridade "Alta"
                 :topicos
                 [{:tipo :topico
                   :nome "Recursividade"
                   :acoes
                   [{:tipo :acao
                     :acao "Estudar"
                     :quantidade 3
                     :unidade "Pomodoros"}]}]}]

    (is (empty? (check materia default-env)))

    (is (empty?
          (check (assoc materia :prioridade nil)
                 default-env)))

    (is (= 1 (count
               (check (assoc materia :prioridade "Urgente")
                      default-env))))

    (is (= 1 (count
               (check (assoc materia :nome "")
                      default-env))))

    (is (= 1 (count
               (check (assoc materia :topicos [])
                      default-env))))))

(deftest teste-programa-valido
  (let [ast
        (study-plan-parser
          "Materia \"Programacao\" {
             Prioridade: Alta;

             Topico \"Recursividade\" {
               Estudar: 3 Pomodoros;
               Revisar: 1 Pomodoro;
             }
           }")]

    (is (some? ast))
    (is (empty? (check ast default-env)))))

(deftest teste-programa-invalido
  (let [ast
        (study-plan-parser
          "Materia \"\" {
             Topico \"\" {
               Estudar: 0 Pomodoros;
               Revisar: 5 Pomodoro;
             }
           }")]

    (is (some? ast))

    (is (= ["Nome da materia invalido."
            "Nome do topico invalido."
            "A quantidade deve ser um inteiro positivo."
            "A unidade nao corresponde a quantidade."]
           (check ast default-env)))))

(deftest teste-nos-invalidos
  (is (= 1 (count
             (check {:tipo :programa :materias []}
                    default-env))))

  (is (= ["Tipo de no desconhecido."]
         (check {:tipo :desconhecido}
                default-env))))