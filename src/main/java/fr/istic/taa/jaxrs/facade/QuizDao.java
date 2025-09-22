package fr.istic.taa.jaxrs.facade;


import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Question;
import fr.istic.taa.jaxrs.model.Quiz;

import java.io.Serializable;
import java.util.List;

public interface QuizDao<K, T extends Serializable> {

    List<Quiz> findByAuteur(Long auteurId);

    List<Question> findQuestionsByQuiz(Long quizId);

    List<Participation> findParticipationsByQuiz(Long quizId);

    Quiz createQuiz(Long authorId, String titre, String description);

    void addQuestionToQuiz(Long quizId, Question question);

    void removeQuestionFromQuiz(Long quizId, Long questionId);

}
