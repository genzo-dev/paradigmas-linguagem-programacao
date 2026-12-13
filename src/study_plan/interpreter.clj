(ns study-plan.interpreter)

(def minutos-por-pomodoro 25)

(def totais-iniciais
  {:pomodoros-estudo 0
   :pomodoros-revisao 0
   :pomodoros-total 0
   :minutos-estudo 0
   :minutos-revisao 0
   :minutos-total 0})

(defn interpret-acao [ast]
  (let [{:keys [acao quantidade]} ast
        minutos (* quantidade minutos-por-pomodoro)]

    (merge
      totais-iniciais

      (case acao

        "Estudar"
        {:pomodoros-estudo quantidade
         :minutos-estudo minutos}

        "Revisar"
        {:pomodoros-revisao quantidade
         :minutos-revisao minutos})

      {:pomodoros-total quantidade
       :minutos-total minutos})))

(defn somar-totais [totais]
  (reduce
    (fn [acumulador atual]
      (merge-with + acumulador atual))
    totais-iniciais
    totais))

(defn interpret-topico [ast]
  (let [acoes (mapv interpret-acao (:acoes ast))]

    {:nome (:nome ast)
     :totais (somar-totais acoes)}))

(defn interpret-materia [ast]
  (let [topicos (mapv interpret-topico (:topicos ast))]

    {:nome (:nome ast)
     :prioridade (:prioridade ast)
     :topicos topicos
     :totais (somar-totais (map :totais topicos))}))

(defn interpret [ast]
  (let [materias (mapv interpret-materia (:materias ast))]

    {:materias materias
     :totais (somar-totais (map :totais materias))}))