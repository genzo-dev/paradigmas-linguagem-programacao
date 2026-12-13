(ns study-plan.parser
  (:require [study-plan.combinators :refer :all]))

;; ==========================================
;; Parsers auxiliares
;; ==========================================

(defn p-regex [pattern mensagem]
  (fn [entrada]
    (let [matcher (re-matcher pattern entrada)]

      (if (.lookingAt matcher)

        (let [valor (.group matcher)]
          [valor (subs entrada (count valor))])

        (erro mensagem 0)))))

(defn parse-ws [entrada]
  ((p-regex
     #"[ \t\r\n\f]*"
     "Esperava espaco em branco")
   entrada))

(defn token [parser]
  (fn [entrada]
    (let [[_ restante] (parse-ws entrada)
          consumidos (- (count entrada)
                        (count restante))
          resultado (parser restante)]

      (if (erro? resultado)
        (ajustar-erro resultado consumidos)
        resultado))))

(defn literal [texto]
  (token (p-string texto)))

(defn simbolo [caractere]
  (token (p-char caractere)))

(defn com-mensagem [mensagem parser]
  (fn [entrada]
    (let [resultado (parser entrada)]

      (if (erro? resultado)
        (assoc resultado :erro mensagem)
        resultado))))


;; ==========================================
;; Terminais da gramática
;; ==========================================

(defn parse-string [entrada]
  ((token
     (p-map
       (fn [texto]
         (subs texto 1 (dec (count texto))))

       (p-regex
         #"\"(?:[^\"\\\n]|\\[^\n])*\""
         "Esperava uma string entre aspas")))
   entrada))

(defn parse-numero [entrada]
  ((token
     (p-map
       bigint
       (p-regex
         #"[0-9]+"
         "Esperava um numero inteiro")))
   entrada))

(defn parse-nivel [entrada]
  ((com-mensagem
     "Esperava uma prioridade: Alta, Media ou Baixa"

     (p-or
       (literal "Alta")
       (literal "Media")
       (literal "Baixa")))
   entrada))

(defn parse-tipo-acao [entrada]
  ((com-mensagem
     "Esperava uma acao: Estudar ou Revisar"

     (p-or
       (literal "Estudar")
       (literal "Revisar")))
   entrada))

(defn parse-unidade [entrada]
  ((com-mensagem
     "Esperava Pomodoro ou Pomodoros"

     (p-or
       (literal "Pomodoros")
       (literal "Pomodoro")))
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
  (let [resultado (parse-start programa)]

    (if (erro? resultado)

      resultado

      (let [[ast resto] resultado
            [_ restante] (parse-ws resto)]

        (if (empty? restante)

          ast

          (erro
            "Conteudo inesperado"
            (- (count programa)
               (count restante))))))))