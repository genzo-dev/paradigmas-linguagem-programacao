(ns study-plan.parser-test
  (:require [clojure.test :refer [deftest is testing]]
            [study-plan.parser :refer :all]
            [study-plan.combinators :refer [erro?]]))


;; ==========================================
;; Testes dos terminais
;; ==========================================

(deftest teste-parse-ws
  (is (= [" \n\t" "Alta"]
         (parse-ws " \n\tAlta")))

  (is (= ["" "Alta"]
         (parse-ws "Alta"))))


(deftest teste-parse-string
  (is (= ["Programacao" ""]
         (parse-string "\"Programacao\"")))

  (is (= ["Banco de Dados" ";"]
         (parse-string " \"Banco de Dados\";")))

  (is (= ["" ""]
         (parse-string "\"\"")))

  (is (erro? (parse-string "Programacao")))

  (is (erro? (parse-string "\"Programacao"))))


(deftest teste-parse-numero
  (is (= [3 " Pomodoros"]
         (parse-numero "3 Pomodoros")))

  (is (= [15 ";"]
         (parse-numero "15;")))

  (is (= [0 ""]
         (parse-numero "0")))

  (is (erro? (parse-numero "-3")))

  (is (erro? (parse-numero "ABC"))))


(deftest teste-parse-nivel
  (is (= ["Alta" ";"] (parse-nivel "Alta;")))
  (is (= ["Media" ";"] (parse-nivel "Media;")))
  (is (= ["Baixa" ";"] (parse-nivel "Baixa;")))
  (is (erro? (parse-nivel "Urgente"))))


(deftest teste-parse-tipo-acao
  (is (= ["Estudar" ":"] (parse-tipo-acao "Estudar:")))
  (is (= ["Revisar" ":"] (parse-tipo-acao "Revisar:")))
  (is (erro? (parse-tipo-acao "Ler"))))


(deftest teste-parse-unidade
  (is (= ["Pomodoro" ";"] (parse-unidade "Pomodoro;")))
  (is (= ["Pomodoros" ";"] (parse-unidade "Pomodoros;")))
  (is (erro? (parse-unidade "Horas"))))


;; ==========================================
;; Testes das regras da gramática
;; ==========================================

(deftest teste-parse-prioridade
  (is (= ["Alta" ""]
         (parse-prioridade "Prioridade: Alta;")))

  (is (erro?
        (parse-prioridade "Prioridade: Urgente;")))

  (is (erro?
        (parse-prioridade "Prioridade: Alta"))))


(deftest teste-parse-acao
  (is (= [{:tipo :acao
           :acao "Estudar"
           :quantidade 3
           :unidade "Pomodoros"} ""]
         (parse-acao "Estudar: 3 Pomodoros;")))

  (is (erro? (parse-acao "Estudar: 3 Horas;")))

  (is (erro? (parse-acao "Estudar: 3 Pomodoros")))

  (is (erro? (parse-acao "Ler: 3 Pomodoros;"))))


(deftest teste-parse-topico
  (is (= [{:tipo :topico
           :nome "Recursividade"
           :acoes
           [{:tipo :acao
             :acao "Estudar"
             :quantidade 3
             :unidade "Pomodoros"}]} ""]
         (parse-topico
           "Topico \"Recursividade\" {
              Estudar: 3 Pomodoros;
            }")))

  (is (erro?
        (parse-topico "Topico \"Recursividade\" {}"))))


(deftest teste-parse-materia
  (testing "Materia com prioridade"
    (let [[ast resto]
          (parse-materia
            "Materia \"Programacao\" {
               Prioridade: Alta;

               Topico \"Recursividade\" {
                 Estudar: 3 Pomodoros;
               }
             }")]

      (is (= "Programacao" (:nome ast)))
      (is (= "Alta" (:prioridade ast)))
      (is (= 1 (count (:topicos ast))))
      (is (= "" resto))))

  (testing "Materia sem prioridade"
    (let [[ast _]
          (parse-materia
            "Materia \"Programacao\" {
               Topico \"Recursividade\" {
                 Estudar: 3 Pomodoros;
               }
             }")]

      (is (= :materia (:tipo ast)))
      (is (nil? (:prioridade ast)))))

  (testing "Materia sem topicos"
    (is (erro?
          (parse-materia "Materia \"Programacao\" {}")))))


;; ==========================================
;; Testes de programas completos
;; ==========================================

(def programa-valido
  "Materia \"Programacao\" {
     Prioridade: Alta;

     Topico \"Recursividade\" {
       Estudar: 3 Pomodoros;
       Revisar: 1 Pomodoro;
     }
   }")


(deftest teste-parse-start
  (let [[ast resto] (parse-start programa-valido)]
    (is (= :programa (:tipo ast)))
    (is (= 1 (count (:materias ast))))
    (is (= "" resto)))

  (is (erro? (parse-start ""))))


(deftest teste-study-plan-parser

  (testing "Programa valido"
    (let [ast (study-plan-parser programa-valido)]
      (is (= :programa (:tipo ast)))
      (is (= 1 (count (:materias ast))))
      (is (= 2
             (count
               (get-in ast [:materias 0 :topicos 0 :acoes]))))))

  (testing "Programa com multiplas materias"
    (let [ast
          (study-plan-parser
            (str programa-valido "\n" programa-valido))]
      (is (= 2 (count (:materias ast))))))

  (testing "Programa vazio"
    (is (erro? (study-plan-parser ""))))

  (testing "Programa com conteudo invalido ao final"
    (is (erro?
          (study-plan-parser
            (str programa-valido " INVALIDO")))))

  (testing "Programa com espacos em branco ao final"
    (is (= (study-plan-parser programa-valido)
           (study-plan-parser
             (str programa-valido "\n\t  "))))))
