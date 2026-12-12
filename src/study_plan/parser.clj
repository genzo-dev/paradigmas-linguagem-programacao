(ns study-plan.parser
  (:require [study-plan.combinators :refer :all]))

;; ==========================================
;; Parsers auxiliares
;; ==========================================

(defn p-regex [pattern]
  (fn [entrada]
    (if-let [valor (re-find pattern entrada)]
      [valor (subs entrada (count valor))]
      nil)))

(defn parse-ws [entrada]
  ((p-regex #"^[ \t\r\n\f]*") entrada))

(defn token [parser]
  (p-map
    second
    (p-seq parse-ws parser)))

(defn literal [texto]
  (token (p-string texto)))

(defn simbolo [caractere]
  (token (p-char caractere)))


;; ==========================================
;; Terminais da gramática
;; ==========================================

(defn parse-string [entrada]
  ((token
     (p-map
       (fn [texto]
         (subs texto 1 (dec (count texto))))
       (p-regex #"^\"(?:[^\"\\\n]|\\[^\n])*\"")))
   entrada))

(defn parse-numero [entrada]
  ((token
     (p-map
       bigint
       (p-regex #"^[0-9]+")))
   entrada))

(defn parse-nivel [entrada]
  ((p-or
     (literal "Alta")
     (literal "Media")
     (literal "Baixa"))
   entrada))

(defn parse-tipo-acao [entrada]
  ((p-or
     (literal "Estudar")
     (literal "Revisar"))
   entrada))

(defn parse-unidade [entrada]
  ((p-or
     (literal "Pomodoros")
     (literal "Pomodoro"))
   entrada))


;; ==========================================
;; Regras da gramática
;; ==========================================

(defn parse-acao [entrada]
  ((p-map
     (fn [[tipo _ quantidade unidade _]]
       {:tipo :acao
        :acao tipo
        :quantidade quantidade
        :unidade unidade})

     (p-seq
       parse-tipo-acao
       (simbolo \:)
       parse-numero
       parse-unidade
       (simbolo \;)))
   entrada))

(defn parse-prioridade [entrada]
  ((p-map
     (fn [[_ _ nivel _]]
       nivel)

     (p-seq
       (literal "Prioridade")
       (simbolo \:)
       parse-nivel
       (simbolo \;)))
   entrada))

(defn parse-topico [entrada]
  ((p-map
     (fn [[_ nome _ acoes _]]
       {:tipo :topico
        :nome nome
        :acoes acoes})

     (p-seq
       (literal "Topico")
       parse-string
       (simbolo \{)
       (p-many1 parse-acao)
       (simbolo \})))
   entrada))

(defn parse-materia [entrada]
  ((p-map
     (fn [[_ nome _ prioridade topicos _]]
       {:tipo :materia
        :nome nome
        :prioridade prioridade
        :topicos topicos})

     (p-seq
       (literal "Materia")
       parse-string
       (simbolo \{)
       (p-optional parse-prioridade)
       (p-many1 parse-topico)
       (simbolo \})))
   entrada))

(defn parse-start [entrada]
  ((p-map
     (fn [materias]
       {:tipo :programa
        :materias materias})

     (p-many1 parse-materia))
   entrada))


;; ==========================================
;; Ponto de entrada do parser
;; ==========================================

(defn study-plan-parser [programa]
  (if-let [[ast resto] (parse-start programa)]
    (let [[_ restante] (parse-ws resto)]
      (if (empty? restante)
        ast
        nil))
    nil))