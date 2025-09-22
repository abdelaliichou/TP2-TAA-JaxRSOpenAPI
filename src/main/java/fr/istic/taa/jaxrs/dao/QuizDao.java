package fr.istic.taa.jaxrs.dao;

import fr.istic.taa.jaxrs.dao.generic.AbstractJpaDao;
import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Question;
import fr.istic.taa.jaxrs.model.Quiz;

import java.util.List;

public class QuizDao extends AbstractJpaDao<Long, Quiz> implements fr.istic.taa.jaxrs.facade.QuizDao {

    // TODO same db communication logic as the playerDao class

    public QuizDao() {
        super(Quiz.class);
    }

    @Override
    public List<Quiz> findByAuteur(Long auteurId) {
        return List.of();
    }

    @Override
    public List<Question> findQuestionsByQuiz(Long quizId) {
        return List.of();
    }

    @Override
    public List<Participation> findParticipationsByQuiz(Long quizId) {
        return List.of();
    }

    @Override
    public Quiz createQuiz(Long authorId, String titre, String description) {
        return null;
    }

    @Override
    public void addQuestionToQuiz(Long quizId, Question question) {}

    @Override
    public void removeQuestionFromQuiz(Long quizId, Long questionId) {}
}
