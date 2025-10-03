package org.example.demo1.models.quiz;

import java.util.*;

public class Quiz {
    private final Map<String, Map<String, Map<String, Boolean>>> quizAndQuestions;

    public Quiz() {
        quizAndQuestions = new HashMap<>();
    }

    public Quiz(Map<String, Map<String, Map<String, Boolean>>> quizAndQuestions) {
        this.quizAndQuestions = quizAndQuestions;
    }

    public void addQuiz(String quizName) {
        quizAndQuestions.putIfAbsent(quizName, new HashMap<>());
    }

    public boolean removeQuiz(String quizName) {
        if (quizAndQuestions.containsKey(quizName)) {
            quizAndQuestions.remove(quizName);
            return true;
        }
        return false;
    }

    public List<String> getQuizNames() {
        List<String> names = new ArrayList<>(100);
        names.addAll(quizAndQuestions.keySet());
        return names;
    }

    public boolean addQuestion(String quizName, String questionName) {
        Map<String, Map<String, Boolean>> questions = quizAndQuestions.get(quizName);
        if (questions == null) {
            return false;
        }
        questions.put(questionName, new HashMap<>());
        return true;
    }

    public boolean removeQuestion(String quizName, String questionName) {
        Map<String, Map<String, Boolean>> questions = quizAndQuestions.get(quizName);
        if (questions != null) {
            return questions.remove(questionName) != null;
        }
        return false;
    }

    public boolean removeOption(String quizName, String questionName, String option) {
        Map<String, Map<String, Boolean>> questions = quizAndQuestions.get(quizName);
        if (questions != null) {
            Map<String, Boolean> options = questions.get(questionName);
            if (options != null) {
                return options.remove(option) != null;
            }
        }
        return false;
    }


    public boolean addOption(String quizName, String questionName, String option, boolean isCorrect) {
        Map<String, Map<String, Boolean>> questions = quizAndQuestions.get(quizName);
        if (questions == null) {
            return false;
        }

        Map<String, Boolean> options = questions.get(questionName);
        if (options == null) {
            return false;
        }

        options.put(option, isCorrect);
        return true;
    }

    public List<String> getQuestionNamesForQuiz(String quizName) {
        List<String> names = new ArrayList<>(100);
        if (quizAndQuestions.containsKey(quizName)) {
            names.addAll(quizAndQuestions.get(quizName).keySet());
            return names;
        }
        return Collections.emptyList();
    }

    public Map<String, Boolean> getOptionsForQuestion(String quizName, String questionName) {
        Map<String, Boolean> names = new HashMap<>(100);
        if (quizAndQuestions.containsKey(quizName)) {
            if (quizAndQuestions.get(quizName).containsKey(questionName)) {
                names.putAll(quizAndQuestions.get(quizName).get(questionName));
                return names;
            }
        }
        return Collections.emptyMap();
    }

    public boolean hasMultipleCorrectAnswers(String quizName, String questionName) {
        Map<String, Map<String, Boolean>> questions = quizAndQuestions.get(quizName);
        if (questions == null) return false;

        Map<String, Boolean> options = questions.get(questionName);
        if (options == null) return false;

        int count = 0;
        for (boolean isCorrect : options.values()) {
            if (isCorrect) {
                count++;
                if (count > 1) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Quiz{" +
                "quizAndQuestions=" + quizAndQuestions +
                '}';
    }
}
