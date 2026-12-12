(ns study-plan.combinators-test
  (:require [clojure.test :refer [deftest is run-tests]]
            [study-plan.combinators :refer :all]))

(deftest teste-p-char
  (is (= [\A "BC"] ((p-char \A) "ABC")))
  (is (= [\A ""] ((p-char \A) "A")))
  (is (nil? ((p-char \A) "BCD")))
  (is (nil? ((p-char \A) ""))))

(deftest teste-p-string
  (is (= ["Materia" " X"]
         ((p-string "Materia") "Materia X")))
  (is (= ["Alta" ""] ((p-string "Alta") "Alta")))
  (is (nil? ((p-string "Alta") "Media")))
  (is (nil? ((p-string "Materia") "Mater")))
  (is (= ["" "ABC"] ((p-string "") "ABC"))))

(deftest teste-p-or
  (let [parser (p-or (p-char \A) (p-char \B))]
    (is (= [\A "BC"] (parser "ABC")))
    (is (= [\B "CD"] (parser "BCD")))
    (is (nil? (parser "CDE")))
    (is (nil? (parser ""))))

  (is (= [\A "C"]
         ((p-or
            (p-seq (p-char \A) (p-char \B))
            (p-char \A))
          "AC"))))

(deftest teste-p-seq
  (let [parser (p-seq (p-char \A) (p-char \B))]
    (is (= [[\A \B] "C"] (parser "ABC")))
    (is (= [[\A \B] ""] (parser "AB")))
    (is (nil? (parser "AX")))
    (is (nil? (parser "XB")))
    (is (nil? (parser "A")))))

(deftest teste-p-many
  (let [parser (p-many (p-char \A))]
    (is (= [[\A \A \A] "BC"] (parser "AAABC")))
    (is (= [[\A] "BC"] (parser "ABC")))
    (is (= [[] "BC"] (parser "BC")))
    (is (= [[] ""] (parser ""))))

  (is (= [[] "ABC"]
         ((p-many (p-string "")) "ABC"))))

(deftest teste-p-optional
  (let [parser (p-optional (p-char \A))]
    (is (= [\A "BC"] (parser "ABC")))
    (is (= [nil "BC"] (parser "BC")))
    (is (= [nil ""] (parser "")))))

(deftest teste-p-map
  (is (= [:Alta ";"]
         ((p-map keyword (p-string "Alta")) "Alta;")))

  (is (= [3 " Pomodoros"]
         ((p-map
            (fn [valor] (Integer/parseInt valor))
            (p-string "3"))
          "3 Pomodoros")))

  (is (nil?
        ((p-map keyword (p-string "Alta")) "Media")))

  (is (= [nil "BC"]
         ((p-map (constantly nil) (p-char \A)) "ABC"))))

(deftest teste-p-many1
  (let [parser (p-many1 (p-char \A))]
    (is (= [[\A \A \A] "BC"] (parser "AAABC")))
    (is (= [[\A] "BC"] (parser "ABC")))
    (is (nil? (parser "BC")))
    (is (nil? (parser "")))))

(defn -main [& _]
  (let [resultado (run-tests 'study-plan.combinators-test)]
    (when (pos? (+ (:fail resultado) (:error resultado)))
      (System/exit 1))))