(ns study-plan.combinators
  (:require [clojure.string :as str]))

;; ==========================================
;; Funções auxiliares de tratamento de erros
;; ==========================================

(defn erro [mensagem pos]
  {:erro mensagem
   :pos pos})

(defn erro? [resultado]
  (and (map? resultado)
       (contains? resultado :erro)))

(defn comprometer-erro [resultado]
  (with-meta resultado
    (assoc (meta resultado) :comprometido true)))


;; Verifica se o erro é comprometido.
(defn erro-comprometido? [resultado]
  (true? (:comprometido (meta resultado))))

(defn ajustar-erro [resultado consumidos]
  (update resultado :pos + consumidos))

(defn melhor-erro [anterior atual]
  (cond
    (nil? anterior) atual

    (> (:pos atual) (:pos anterior)) atual

    (and (= (:pos atual) (:pos anterior))
         (erro-comprometido? atual))
    atual

    :else anterior))

;; ==========================================
;; Parser Combinators
;; ==========================================

(defn p-char [esperado]
  (fn [entrada]
    (if (and (seq entrada)
             (= (first entrada) esperado))
      [esperado (subs entrada 1)]
      (erro (str "Esperava '" esperado "'") 0))))

(defn p-string [esperado]
  (fn [entrada]
    (if (str/starts-with? entrada esperado)
      [esperado (subs entrada (count esperado))]
      (erro (str "Esperava \"" esperado "\"") 0))))

(defn p-or [& parsers]
  (fn [entrada]
    (loop [restantes parsers
           falha nil]

      (if (empty? restantes)

        (or falha
            (erro "Nenhuma alternativa encontrada" 0))

        (let [resultado ((first restantes) entrada)]

          (if (erro? resultado)
            (recur (rest restantes)
                   (melhor-erro falha resultado))
            resultado))))))

(defn p-seq [& parsers]
  (fn [entrada]
    (loop [restantes parsers
           resultados []
           atual entrada]

      (if (empty? restantes)

        [resultados atual]

        (let [resultado ((first restantes) atual)
              consumidos (- (count entrada)
                            (count atual))]

          (if (erro? resultado)

            (let [falha (ajustar-erro resultado consumidos)]
              (if (pos? consumidos)
                (comprometer-erro falha)
                falha))

            (let [[valor resto] resultado]
              (recur (rest restantes)
                     (conj resultados valor)
                     resto))))))))

(defn p-many [parser]
  (fn [entrada]
    (loop [resultados []
           atual entrada]

      (let [resultado (parser atual)]

        (if (erro? resultado)

          (if (erro-comprometido? resultado)
            (ajustar-erro
              resultado
              (- (count entrada) (count atual)))

            [resultados atual])

          (let [[valor resto] resultado]

            (if (= atual resto)
              [resultados atual]

              (recur (conj resultados valor)
                     resto))))))))

(defn p-optional [parser]
  (fn [entrada]
    (let [resultado (parser entrada)]

      (if (erro? resultado)

        (if (erro-comprometido? resultado)
          resultado
          [nil entrada])

        resultado))))

(defn p-map [transformar parser]
  (fn [entrada]
    (let [resultado (parser entrada)]

      (if (erro? resultado)

        resultado

        (let [[valor resto] resultado]
          [(transformar valor) resto])))))

(defn p-many1 [parser]
  (fn [entrada]
    (let [primeiro (parser entrada)]

      (if (erro? primeiro)

        primeiro

        (let [[valor resto] primeiro]

          (if (= entrada resto)

            (erro "Esperava pelo menos uma ocorrencia" 0)

            (let [resultado ((p-many parser) resto)]

              (if (erro? resultado)

                (comprometer-erro
                  (ajustar-erro
                    resultado
                    (- (count entrada) (count resto))))

                (let [[valores restante] resultado]
                  [(into [valor] valores) restante])))))))))