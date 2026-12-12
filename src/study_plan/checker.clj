(ns study-plan.checker
  (:require [clojure.string :as str]))

(def default-env
  {:prioridades #{"Alta" "Media" "Baixa"}
   :acoes #{"Estudar" "Revisar"}
   :unidades #{"Pomodoro" "Pomodoros"}})

(defn nome-valido? [nome]
  (and (string? nome)
       (not (str/blank? nome))))

(defn quantidade-valida? [quantidade]
  (and (integer? quantidade)
       (pos? quantidade)))

(defn unidade-compativel? [quantidade unidade]
  (if (= quantidade 1)
    (= unidade "Pomodoro")
    (= unidade "Pomodoros")))

(defn check-acao [ast env]
  (let [{:keys [acao quantidade unidade]} ast]

    (cond-> []

      (not (contains? (:acoes env) acao))
      (conj "Tipo de acao invalido.")

      (not (quantidade-valida? quantidade))
      (conj "A quantidade deve ser um inteiro positivo.")

      (not (contains? (:unidades env) unidade))
      (conj "Unidade invalida.")

      (and (quantidade-valida? quantidade)
           (contains? (:unidades env) unidade)
           (not (unidade-compativel? quantidade unidade)))
      (conj "A unidade nao corresponde a quantidade."))))

(declare check)

(defn check-children [children env]
  (reduce
    (fn [erros child]
      (into erros (check child env)))
    []
    children))

(defn check-topico [ast env]
  (let [{:keys [nome acoes]} ast

        erros
        (cond-> []
          (not (nome-valido? nome))
          (conj "Nome do topico invalido.")

          (not (and (vector? acoes) (seq acoes)))
          (conj "O topico deve possuir pelo menos uma acao."))]

    (if (vector? acoes)
      (into erros (check-children acoes env))
      erros)))

(defn check-materia [ast env]
  (let [{:keys [nome prioridade topicos]} ast

        erros
        (cond-> []
          (not (nome-valido? nome))
          (conj "Nome da materia invalido.")

          (and (some? prioridade)
               (not (contains? (:prioridades env) prioridade)))
          (conj "Prioridade invalida.")

          (not (and (vector? topicos) (seq topicos)))
          (conj "A materia deve possuir pelo menos um topico."))]

    (if (vector? topicos)
      (into erros (check-children topicos env))
      erros)))

(defn check-programa [ast env]
  (let [materias (:materias ast)]

    (if (and (vector? materias) (seq materias))
      (check-children materias env)
      ["O programa deve possuir pelo menos uma materia."])))

(defn check [ast env]
  (case (:tipo ast)

    :programa (check-programa ast env)

    :materia (check-materia ast env)

    :topico (check-topico ast env)

    :acao (check-acao ast env)

    ["Tipo de no desconhecido."]))