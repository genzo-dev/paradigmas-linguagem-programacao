(ns study-plan.combinators
  (:require [clojure.string :as str]))

(defn p-char [esperado]
  (fn [entrada]
    (if (and (seq entrada)
             (= (first entrada) esperado))
      [esperado (subs entrada 1)]
      nil)))

(defn p-string [esperado]
  (fn [entrada]
    (if (str/starts-with? entrada esperado)
      [esperado (subs entrada (count esperado))]
      nil)))


(defn p-or [& parsers]
  (fn [entrada]
    (some
      (fn [parser]
        (parser entrada))
      parsers)))

(defn p-seq [& parsers]
  (fn [entrada]
    (loop [restantes parsers
           resultados []
           atual entrada]
      (if (empty? restantes)
        [resultados atual]
        (if-let [[valor resto] ((first restantes) atual)]
          (recur (rest restantes)
                 (conj resultados valor)
                 resto)
          nil)))))

(defn p-many [parser]
  (fn [entrada]
    (loop [resultados []
           atual entrada]
      (if-let [[valor resto] (parser atual)]
        (if (= atual resto)
          [resultados atual]
          (recur (conj resultados valor)
                 resto))
        [resultados atual]))))

(defn p-optional [parser]
  (fn [entrada]
    (if-let [resultado (parser entrada)]
      resultado
      [nil entrada])))

(defn p-map [transformar parser]
  (fn [entrada]
    (if-let [[valor resto] (parser entrada)]
      [(transformar valor) resto]
      nil)))

(defn p-many1 [parser]
  (let [repetir (p-many parser)]
    (fn [entrada]
      (let [[valores resto] (repetir entrada)]
        (if (seq valores)
          [valores resto]
          nil)))))