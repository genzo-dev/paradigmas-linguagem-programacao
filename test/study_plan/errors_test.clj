(ns study-plan.errors-test
  (:require [clojure.test :refer [deftest is]]
            [study-plan.combinators :refer :all]
            [study-plan.parser :refer [study-plan-parser]]
            [study-plan.core :refer [localizar-erro]]))

(deftest teste-erro-p-char
  (is (= {:erro "Esperava 'A'"
          :pos 0}

         ((p-char \A) "BCD"))))

(deftest teste-erro-p-string
  (is (= {:erro "Esperava \"Materia\""
          :pos 0}

         ((p-string "Materia") "Topico"))))

(deftest teste-erro-p-seq
  (is (= {:erro "Esperava 'C'"
          :pos 2}

         ((p-seq
            (p-char \A)
            (p-char \B)
            (p-char \C))
          "ABX"))))

(deftest teste-erro-p-or
  (is (= {:erro "Esperava 'C'"
          :pos 2}

         ((p-or
            (p-seq
              (p-char \A)
              (p-char \B)
              (p-char \C))

            (p-char \D))
          "ABX"))))

(deftest teste-erro-p-many
  (is (= {:erro "Esperava 'B'"
          :pos 3}

         ((p-many
            (p-seq
              (p-char \A)
              (p-char \B)))
          "ABAX"))))

(deftest teste-erro-p-optional
  (is (= {:erro "Esperava 'B'"
          :pos 1}

         ((p-optional
            (p-seq
              (p-char \A)
              (p-char \B)))
          "AX"))))

(deftest teste-erro-p-map
  (is (= {:erro "Esperava \"Alta\""
          :pos 0}

         ((p-map keyword (p-string "Alta"))
          "Media"))))

(deftest teste-erro-p-many1
  (is (= {:erro "Esperava 'A'"
          :pos 0}

         ((p-many1 (p-char \A)) "BCD"))))

(deftest teste-ponto-e-virgula-ausente
  (let [programa
        "Materia \"Programacao\" {
           Topico \"Recursividade\" {
             Estudar: 3 Pomodoros
           }
         }"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Esperava ';'"
           (:erro resultado)))

    (is (= (.indexOf programa "}")
           (:pos resultado)))))

(deftest teste-prioridade-invalida
  (let [programa
        "Materia \"Programacao\" {
           Prioridade: Urgente;

           Topico \"Recursividade\" {
             Estudar: 3 Pomodoros;
           }
         }"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Esperava uma prioridade: Alta, Media ou Baixa"
           (:erro resultado)))

    (is (= (.indexOf programa "Urgente")
           (:pos resultado)))))

(deftest teste-numero-invalido
  (let [programa
        "Materia \"Programacao\" {
           Topico \"Recursividade\" {
             Estudar: tres Pomodoros;
           }
         }"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Esperava um numero inteiro"
           (:erro resultado)))

    (is (= (.indexOf programa "tres")
           (:pos resultado)))))

(deftest teste-chave-ausente
  (let [programa
        "Materia \"Programacao\" {
           Topico \"Recursividade\" {
             Estudar: 3 Pomodoros;
           }"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Esperava '}'"
           (:erro resultado)))

    (is (= (count programa)
           (:pos resultado)))))

(deftest teste-conteudo-inesperado
  (let [programa
        "Materia \"A\" {
           Topico \"B\" {
             Estudar: 1 Pomodoro;
           }
         } INVALIDO"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Conteudo inesperado"
           (:erro resultado)))

    (is (= (.indexOf programa "INVALIDO")
           (:pos resultado)))))

(deftest teste-erro-segunda-materia
  (let [programa
        "Materia \"A\" {
           Topico \"B\" {
             Estudar: 1 Pomodoro;
           }
         }

         Materia \"C\" {
           Topico \"D\" {
             Revisar: 2 Horas;
           }
         }"

        resultado (study-plan-parser programa)]

    (is (erro? resultado))

    (is (= "Esperava Pomodoro ou Pomodoros"
           (:erro resultado)))

    (is (= (.indexOf programa "Horas")
           (:pos resultado)))))

(deftest teste-prioridade-opcional
  (let [resultado
        (study-plan-parser
          "Materia \"A\" {

             Topico \"B\" {
               Estudar: 1 Pomodoro;
             }

           }")]

    (is (not (erro? resultado)))

    (is (= :programa (:tipo resultado)))

    (is (nil? (get-in resultado
                      [:materias 0 :prioridade])))))

(deftest teste-localizar-erro
  (is (= {:linha 1 :coluna 1}
         (localizar-erro "ABC" 0)))

  (is (= {:linha 1 :coluna 3}
         (localizar-erro "ABC" 2)))

  (is (= {:linha 2 :coluna 1}
         (localizar-erro "ABC\nDEF" 4)))

  (is (= {:linha 2 :coluna 3}
         (localizar-erro "ABC\nDEF" 6)))

  (is (= {:linha 2 :coluna 4}
         (localizar-erro "ABC\nDEF" 7))))